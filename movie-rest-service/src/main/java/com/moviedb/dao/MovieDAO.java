package com.moviedb.dao;

import com.moviedb.config.DatabaseConfig;
import com.moviedb.model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MovieDAO {

    public Movie addMovie(Movie movie) throws SQLException {
        String sql = "INSERT INTO movie (movieID, title, `year`, director) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, movie.getMovieID());
            ps.setString(2, movie.getTitle());
            ps.setInt(3, movie.getYear());
            ps.setString(4, movie.getDirector());
            ps.executeUpdate();
            return movie;
        }
    }

    public Movie findById(int movieID) throws SQLException {
        String sql = "SELECT movieID, title, `year`, director FROM movie WHERE movieID = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, movieID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    public List<Movie> findAll() throws SQLException {
        String sql = "SELECT movieID, title, `year`, director FROM movie ORDER BY movieID ASC";
        List<Movie> movies = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                movies.add(mapRow(rs));
            }
        }
        return movies;
    }

    public Movie updateMovie(int movieID, Movie updated) throws SQLException {
        Movie existing = findById(movieID);
        if (existing == null) {
            return null;
        }

        String newTitle = (updated.getTitle() != null && !updated.getTitle().isBlank())
                ? updated.getTitle().trim()
                : existing.getTitle();
        int newYear = (updated.getYear() > 0)
                ? updated.getYear()
                : existing.getYear();
        String newDirector = (updated.getDirector() != null && !updated.getDirector().isBlank())
                ? updated.getDirector().trim()
                : existing.getDirector();

        String sql = "UPDATE movie SET title = ?, `year` = ?, director = ? WHERE movieID = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newTitle);
            ps.setInt(2, newYear);
            ps.setString(3, newDirector);
            ps.setInt(4, movieID);
            ps.executeUpdate();
        }
        return new Movie(movieID, newTitle, newYear, newDirector);
    }

    public boolean deleteMovie(int movieID) throws SQLException {
        String sql = "DELETE FROM movie WHERE movieID = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, movieID);
            return ps.executeUpdate() > 0;
        }
    }

    private Movie mapRow(ResultSet rs) throws SQLException {
        return new Movie(
                rs.getInt("movieID"),
                rs.getString("title"),
                rs.getInt("year"),
                rs.getString("director")
        );
    }
}
