// TrackErrorMainReq.java
package com.htkg.htkgbackend.pojo.req;

import lombok.Data;

@Data
public class TrackErrorMainReq {
    private String model;    // Model name for filtering main table
    private int page;        // Page number for pagination
    private int pageSize;    // Number of items per page
}