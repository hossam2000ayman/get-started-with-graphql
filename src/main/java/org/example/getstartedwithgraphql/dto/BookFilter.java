package org.example.getstartedwithgraphql.dto;

import org.example.getstartedwithgraphql.domain.Rating;

public class BookFilter {
    private Rating rating;
    private Integer minPages;
    private Integer maxPages;
    private String titleContains;

    public BookFilter() {
    }

    public Rating getRating() {
        return rating;
    }

    public void setRating(Rating rating) {
        this.rating = rating;
    }

    public Integer getMinPages() {
        return minPages;
    }

    public void setMinPages(Integer minPages) {
        this.minPages = minPages;
    }

    public Integer getMaxPages() {
        return maxPages;
    }

    public void setMaxPages(Integer maxPages) {
        this.maxPages = maxPages;
    }

    public String getTitleContains() {
        return titleContains;
    }

    public void setTitleContains(String titleContains) {
        this.titleContains = titleContains;
    }
}
