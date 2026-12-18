package com.moviedb.resource;

import com.moviedb.dao.MovieDAO;
import com.moviedb.model.ApiResponse;
import com.moviedb.model.DeleteResponse;
import com.moviedb.model.Movie;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

@Path("/movies")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MovieResource {

    private final MovieDAO movieDAO = new MovieDAO();

    /**
     * A. Add a movie
     * POST /api/movies
     */
    @POST
    public Response addMovie(Movie movie) {
        if (movie == null || movie.getMovieID() <= 0 || isBlank(movie.getTitle())
                || movie.getYear() <= 0 || isBlank(movie.getDirector())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiResponse("movieID, title, year, and director are all required."))
                    .build();
        }
        try {
            Movie created = movieDAO.addMovie(movie);
            return Response.status(Response.Status.CREATED)
                    .entity(new ApiResponse(
                            "Movie '" + created.getTitle() + "' (ID: " + created.getMovieID() + ") added successfully.",
                            created
                    ))
                    .build();
        } catch (SQLIntegrityConstraintViolationException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ApiResponse("A movie with ID " + movie.getMovieID() + " already exists."))
                    .build();
        } catch (SQLException e) {
            return serverError(e);
        }
    }

    /**
     * B. Find a movie by ID
     * GET /api/movies/{id}
     */
    @GET
    @Path("/{id}")
    public Response findMovie(@PathParam("id") int id) {
        try {
            Movie movie = movieDAO.findById(id);
            if (movie == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ApiResponse("Movie with ID " + id + " not found."))
                        .build();
            }
            return Response.ok(movie).build();
        } catch (SQLException e) {
            return serverError(e);
        }
    }

    /**
     * C. Find all movies
     * GET /api/movies
     */
    @GET
    public Response findAllMovies() {
        try {
            List<Movie> movies = movieDAO.findAll();
            return Response.ok(movies).build();
        } catch (SQLException e) {
            return serverError(e);
        }
    }

    /**
     * D. Update a movie
     * PUT /api/movies/{id}
     */
    @PUT
    @Path("/{id}")
    public Response updateMovie(@PathParam("id") int id, Movie updated) {
        if (updated == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiResponse("Request body is required."))
                    .build();
        }
        try {
            Movie saved = movieDAO.updateMovie(id, updated);
            if (saved == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ApiResponse("Movie with ID " + id + " not found."))
                        .build();
            }
            return Response.ok(new ApiResponse(
                    "Movie ID " + id + " updated successfully.",
                    saved
            )).build();
        } catch (SQLException e) {
            return serverError(e);
        }
    }

    /**
     * E. Delete a movie
     * DELETE /api/movies/{id}
     * Returns a deletion confirmation message AND the remaining movies list.
     */
    @DELETE
    @Path("/{id}")
    public Response deleteMovie(@PathParam("id") int id) {
        try {
            Movie existing = movieDAO.findById(id);
            if (existing == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ApiResponse("Movie with ID " + id + " not found."))
                        .build();
            }
            movieDAO.deleteMovie(id);
            List<Movie> remaining = movieDAO.findAll();
            String msg = "Movie '" + existing.getTitle() + "' (ID: " + id + ") has been deleted.";
            return Response.ok(new DeleteResponse(msg, remaining)).build();
        } catch (SQLException e) {
            return serverError(e);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private Response serverError(SQLException e) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ApiResponse("Database error: " + e.getMessage()))
                .build();
    }
}
