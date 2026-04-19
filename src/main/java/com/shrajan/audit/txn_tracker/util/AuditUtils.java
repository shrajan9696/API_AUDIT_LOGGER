package com.shrajan.audit.txn_tracker.util;

public class AuditUtils {

    public static String getAPIStatus(int statusCode){
        if(statusCode>=200 && statusCode<=300) return "SUCCESS";
        return "FAILURE";
    }

}
