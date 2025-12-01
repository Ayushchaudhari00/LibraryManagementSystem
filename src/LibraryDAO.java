import jdk.jshell.spi.SPIResolutionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LibraryDAO {
    public static boolean addBook(Book book) {
        try (Connection cn = DbUtil.getConnection()) {
            String sql = "INSERT INTO books(name,author,publisher,quantity) VALUES(?,?,?,?)";
            PreparedStatement ps = cn.prepareStatement(sql);
             ps.setString(1,book.getName());
             ps.setString(2,book.getAuthor());
             ps.setString(3,book.getPublisher());
             ps.setInt(4,book.getQuantity());
             int row = ps.executeUpdate();

             return row>0;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }

    }
    public  Book getBookById(int id){
        try{Connection cn = DbUtil.getConnection();
            String sql = "SELECT id,name,author,publisher,quantity FROM books WHERE id = ?";
            PreparedStatement ps = cn.prepareStatement(sql);
           ps.setInt(1,id);
           try(ResultSet rs  = ps.executeQuery()){
               if(rs.next()){
                   return mapRowToBook(rs);
               }
           }
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
        return null;
    }

    public Book getBookByName(String name){
            String sql = "SELECT id, name, author, publisher, quantity FROM books WHERE name ILIKE ? LIMIT 1";
        try(Connection cn = DbUtil.getConnection()){
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setString(1,name);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()) {
                    return mapRowToBook(rs);
                }
            }
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
        return null;
    }


    public Boolean UpdateBook(Book book){
        String sql = "UPDATE books SET name = ?, author = ?, publisher = ?, quantity = ? WHERE id = ?";
        try(Connection cn = DbUtil.getConnection()){
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setString(1,book.getName());
            ps.setString(2,book.getAuthor());
            ps.setString(3,book.getPublisher());
            ps.setInt(4,book.getQuantity());
            ps.setInt(5,book.getId());
            int rows = ps.executeUpdate();
            return rows>0 ;

        }catch (SQLException e){ System.out.println(e.getMessage());
        return false;
        }
    }
    public Boolean Delete(int id){
        String sql = "DELETE FROM books WHERE id = ?";
        try(Connection cn = DbUtil.getConnection()){
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setInt(1,id);
            int rows = ps.executeUpdate();
            return rows>0;
        }catch(SQLException e){
            System.out.println(e.getMessage());
            return false;
        }
    }
    public List<Book> getAllBooks(){
        List<Book> list = new ArrayList<>();
        String sql = "SELECT id, name, author, publisher, quantity FROM books ORDER BY id";
        try(Connection cn = DbUtil.getConnection()) {
            PreparedStatement ps = cn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                list.add(mapRowToBook(rs));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return list;
    }
    public boolean isBookAvailable(int id) {
        String sql = "SELECT quantity FROM books WHERE id = ?";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("quantity") > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("isBookAvailable error: " + e.getMessage());
        }
        return false;
    }
    public boolean borrowBook(int bookId) {
        String selectSql = "SELECT quantity FROM books WHERE id = ? FOR UPDATE";
        String updateSql = "UPDATE books SET quantity = ? WHERE id = ?";

        try (Connection cn = DbUtil.getConnection()) {
            cn.setAutoCommit(false); // start transaction
            try (PreparedStatement psSel = cn.prepareStatement(selectSql)) {
                psSel.setInt(1, bookId);
                try (ResultSet rs = psSel.executeQuery()) {
                    if (!rs.next()) {
                        cn.rollback();
                        return false;
                    }

                    int qty = rs.getInt("quantity");
                    if (qty <= 0) {
                        cn.rollback();
                        return false; // no copies available
                    }

                    try (PreparedStatement psUpd = cn.prepareStatement(updateSql)) {
                        psUpd.setInt(1, qty - 1);
                        psUpd.setInt(2, bookId);
                        int rows = psUpd.executeUpdate();
                        if (rows == 1) {
                            cn.commit();
                            return true;
                        } else {
                            cn.rollback();
                            return false;
                        }
                    }
                }
            } catch (SQLException e) {
                try { cn.rollback(); } catch (SQLException ignored) {}
                System.out.println("borrowBook error: " + e.getMessage());
                return false;
            } finally {
                try { cn.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        } catch (SQLException e) {
            System.out.println("borrowBook (connection) error: " + e.getMessage());
            return false;
        }
    }

    public boolean returnBook(int bookId) {
        String selectSql = "SELECT quantity FROM books WHERE id = ? FOR UPDATE";
        String updateSql = "UPDATE books SET quantity = ? WHERE id = ?";

        try (Connection cn = DbUtil.getConnection()) {
            cn.setAutoCommit(false); // start transaction
            try (PreparedStatement psSel = cn.prepareStatement(selectSql)) {
                psSel.setInt(1, bookId);
                try (ResultSet rs = psSel.executeQuery()) {
                    if (!rs.next()) {
                        cn.rollback();
                        return false;
                    }

                    int qty = rs.getInt("quantity");

                    try (PreparedStatement psUpd = cn.prepareStatement(updateSql)) {
                        psUpd.setInt(1, qty + 1);
                        psUpd.setInt(2, bookId);
                        int rows = psUpd.executeUpdate();
                        if (rows == 1) {
                            cn.commit();
                            return true;
                        } else {
                            cn.rollback();
                            return false;
                        }
                    }
                }
            } catch (SQLException e) {
                try { cn.rollback(); } catch (SQLException ignored) {}
                System.out.println("returnBook error: " + e.getMessage());
                return false;
            } finally {
                try { cn.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        } catch (SQLException e) {
            System.out.println("returnBook (connection) error: " + e.getMessage());
            return false;
        }
    }


    // Helper: map ResultSet row -> Book
    private Book mapRowToBook(ResultSet rs) throws SQLException {
        return new Book(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("author"),
                rs.getString("publisher"),
                rs.getInt("quantity")
        );
    }
}
