package org.example.getstartedwithgraphql.dto;

public class BookSort {
    private BookSortField field;
    private SortDirection direction;

    public BookSort() {
    }

    public BookSort(BookSortField field, SortDirection direction) {
        this.field = field;
        this.direction = direction;
    }

    public BookSortField getField() {
        return field;
    }

    public void setField(BookSortField field) {
        this.field = field;
    }

    public SortDirection getDirection() {
        return direction;
    }

    public void setDirection(SortDirection direction) {
        this.direction = direction;
    }
}
