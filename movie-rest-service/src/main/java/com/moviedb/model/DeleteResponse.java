package com.moviedb.model;

import java.util.List;

public class DeleteResponse {
    private String message;
    private List<Movie> remainingMovies;

    public DeleteResponse() {
    }

    public DeleteResponse(String message, List<Movie> remainingMovies) {
        this.message = message;
        this.remainingMovies = remainingMovies;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<Movie> getRemainingMovies() {
        return remainingMovies;
    }

    public void setRemainingMovies(List<Movie> remainingMovies) {
        this.remainingMovies = remainingMovies;
    }
}
