package com.example.demo.utils;


import com.example.demo.dto.GenericResponse;
import com.example.demo.dto.Pagination;
import com.example.demo.utils.constants.Constants;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Component
public class GenericUtils {

    public static ResponseEntity<Object> noRecordsFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(GenericResponse.GenericResponseData.builder()
                        .status(ResponseStatus.FAILED.getStatus())
                        .data(new ArrayList<>())
                        .message(Constants.RECORD_NOT_FOUND)
                        .msgDeveloper(Constants.RECORD_NOT_FOUND)
                        .build());
    }

    public static Map<String, Object> getRecordsResponse(Map<String, String> getParams, Pagination pagination, List<?> ls)
    {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(Constants.PAGE, pagination.getPage());
        map.put(Constants.PAGESIZE, pagination.getPageSize());
        map.put(Constants.TOTALPAGES, pagination.getTotalPages());
        map.put(Constants.TOTALCOUNT, pagination.getTotalCount());
        map.put("data", ls);

        Map responsesLs = new HashMap<>();
        responsesLs.put("data", ls);

        return getParams.containsKey(Constants.PAGE) ? map : responsesLs;
    }

    public static Date formatDate2(String date, String time) throws ParseException {
        String newDate = date + " " + time;
        System.out.println(newDate);
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").parse(newDate);
    }

    public static String formatDate(Date date,String format) {
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        return formatter.format(date);
    }
}
