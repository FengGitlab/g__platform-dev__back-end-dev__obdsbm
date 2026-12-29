/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.annotation.JsonInclude
 *  com.fasterxml.jackson.annotation.JsonInclude$Include
 *  com.orbita.obdsbm.view.OperationResult
 *  com.orbita.obdsbm.view.OperationResult$RESULT_TYPE_ENUM
 */
package com.orbita.obdsbm.view;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.orbita.obdsbm.view.OperationResult;

/*
 * Exception performing whole class analysis ignored.
 */
@JsonInclude(value=JsonInclude.Include.NON_NULL)
public class OperationResult {
    private static final String FINISH = "100000";
    private static final String ERROR = "999999";
    private RESULT_TYPE_ENUM type;
    private String code;
    private Object data;

    public static OperationResult buildFinishResult() {
        return OperationResult.buildFinishResult(null);
    }

    public static OperationResult buildFinishResult(Object data) {
        OperationResult operationResult = new OperationResult();
        operationResult.setType(RESULT_TYPE_ENUM.FINISH);
        operationResult.setCode("100000");
        operationResult.setData(data);
        return operationResult;
    }

    public static OperationResult buildErrorResult() {
        return OperationResult.buildErrorResult(null);
    }

    public static OperationResult buildErrorResult(Object data) {
        OperationResult operationResult = new OperationResult();
        operationResult.setType(RESULT_TYPE_ENUM.ERROR);
        operationResult.setCode("999999");
        operationResult.setData(data);
        return operationResult;
    }

    public RESULT_TYPE_ENUM getType() {
        return this.type;
    }

    public String getCode() {
        return this.code;
    }

    public Object getData() {
        return this.data;
    }

    public void setType(RESULT_TYPE_ENUM type) {
        this.type = type;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setData(Object data) {
        this.data = data;
    }
}

