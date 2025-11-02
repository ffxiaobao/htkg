package com.htkg.htkgbackend.pojo.res;


import lombok.Data;
import org.apache.poi.ss.formula.functions.T;

import java.io.Serializable;

@Data
public class Result implements Serializable {
    private static final long serialVersionUID = 1L;
    private int code;
    private String Msg;
    private String[] Data;
    private String percentage;

}
