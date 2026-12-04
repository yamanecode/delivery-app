package com.deliverytech.delivery_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;
import java.util.List;

@Schema(description = "Wrapper for paginated responses")
public class PagedResponseWrapper<T> {

    @Schema(description = "List of items on the current page")
    private List<T> content;

    @Schema(description = "Pagination information")
    private PageInfo page;

    @Schema(description = "Navigation links")
    private PageLinks links;

    public PagedResponseWrapper(Page<T> page) {
        this.content = page.getContent();
        this.page = new PageInfo(
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages(),
            page.isFirst(),
            page.isLast()
        );
        this.links = new PageLinks(page);
    }

    @Schema(description = "Pagination information")
    public static class PageInfo {
        @Schema(description = "Current page number (zero-based)", example = "0")
        private int number;

        @Schema(description = "Page size", example = "10")
        private int size;

        @Schema(description = "Total number of elements", example = "50")
        private long totalElements;

        @Schema(description = "Total number of pages", example = "5")
        private int totalPages;

        @Schema(description = "Is the first page", example = "true")
        private boolean first;

        @Schema(description = "Is the last page", example = "false")
        private boolean last;

        public PageInfo(int number, int size, long totalElements, int totalPages,
                       boolean first, boolean last) {
            this.number = number;
            this.size = size;
            this.totalElements = totalElements;
            this.totalPages = totalPages;
            this.first = first;
            this.last = last;
        }

        // Getters
        public int getNumber() { return number; }
        public int getSize() { return size; }
        public long getTotalElements() { return totalElements; }
        public int getTotalPages() { return totalPages; }
        public boolean isFirst() { return first; }
        public boolean isLast() { return last; }
    }

    @Schema(description = "Navigation links")
    public static class PageLinks {
        @Schema(description = "Link to the first page")
        private String first;

        @Schema(description = "Link to the last page")
        private String last;

        @Schema(description = "Link to the next page")
        private String next;

        @Schema(description = "Link to the previous page")
        private String prev;

        public PageLinks(Page<?> page) {
            String baseUrl = "/api";
            this.first = baseUrl + "?page=0&size=" + page.getSize();
            this.last = baseUrl + "?page=" + (page.getTotalPages() - 1) + "&size=" + page.getSize();

            if (page.hasNext()) {
                this.next = baseUrl + "?page=" + (page.getNumber() + 1) + "&size=" + page.getSize();
            }

            if (page.hasPrevious()) {
                this.prev = baseUrl + "?page=" + (page.getNumber() - 1) + "&size=" + page.getSize();
            }
        }

        // Getters
        public String getFirst() { return first; }
        public String getLast() { return last; }
        public String getNext() { return next; }
        public String getPrev() { return prev; }
    }

    // Getters
    public List<T> getContent() { return content; }
    public PageInfo getPage() { return page; }
    public PageLinks getLinks() { return links; }
}
