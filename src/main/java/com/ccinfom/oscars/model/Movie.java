package com.ccinfom.oscars.model;

public class Movie {
    private int movieId;
    private String movieTitle;
    private String director;
    private String genre;
    private int durationInMinutes;
    private String ageRating;
    private String releaseDate;
    
    public int getMovieId() { 
        return movieId; 
    }
    public void setMovieId(int movieId) { 
        this.movieId = movieId; 
    }

    public String getMovieTitle() { 
        return movieTitle; 
    }
    public void setMovieTitle(String movieTitle) { 
        this.movieTitle = movieTitle; 
    }

    public String getDirector() { 
        return director; 
    }
    public void setDirector(String director) {
        this.director = director; 
    }

    public String getGenre() { 
        return genre; 
    }
    public void setGenre(String genre) { 
        this.genre = genre; 
    }

    public int getDurationInMinutes() { 
        return durationInMinutes; 
    }
    public void setDurationInMinutes(int durationInMinutes) { 
        this.durationInMinutes = durationInMinutes; 
    }

    public String getAgeRating() { 
        return ageRating; 
    }
    public void setAgeRating(String ageRating) { 
        this.ageRating = ageRating; 
    }

    public String getReleaseDate() { 
        return releaseDate; 
    }
    public void setReleaseDate(String releaseDate) { 
        this.releaseDate = releaseDate; 
    }
}