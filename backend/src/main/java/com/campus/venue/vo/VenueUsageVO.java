package com.campus.venue.vo;

import lombok.Data;

@Data
public class VenueUsageVO {

    private Long venueId;
    private String venueName;
    private Long totalCount;
    private Long approvedCount;
}
