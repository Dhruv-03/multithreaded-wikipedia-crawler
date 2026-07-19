package org.wikicrawler.database;

import org.wikicrawler.model.WikipediaArticle;

import java.sql.*;

public class DatabaseManager {
    private static final String URL =
            "jdbc:postgresql://localhost:5432/wikicrawler";

    private static final String USER =
            "YOUR_USERNAME";

    private static final String PASSWORD =
            "YOUR_PASSWORD";

    public DatabaseManager() throws SQLException {
    }

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }

    public static void saveArticle(WikipediaArticle article) throws SQLException {
        String sql =
                "INSERT INTO articles " +
                        "(title,summary,image_url,page_url,response_time_ms,crawl_time)" +
                        " VALUES(?,?,?,?,?,?)";

        Connection conn = getConnection();

        PreparedStatement stmt = conn.prepareStatement(sql);

        stmt.setString(1, article.getTitle());

        stmt.setString(2,article.getSummary());

        stmt.setString(3,article.getImageUrl());

        stmt.setString(4,article.getPageUrl());

        stmt.setLong(5, article.getResponseTime());

        stmt.setTimestamp(6, Timestamp.valueOf(article.getCrawlTime()));

        stmt.executeUpdate();

        stmt.close();

        conn.close();
    }

    static void main() {


    }


}
