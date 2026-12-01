package com.cashgate.chobi.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

public class TextResponse {
    ArrayList<Object> allLabels = new ArrayList<Object>();
    AuxInfo AuxInfoObject;
    ArrayList<Object> businessLabels = new ArrayList<Object>();
    private float code;
    private float finalResult;
    private String message;
    private String requestId;
    private float resultType;
    private String riskDescription;
    RiskDetail RiskDetailObject;
    private String riskLabel1;
    private String riskLabel2;
    private String riskLabel3;
    private String riskLevel;


    // Getter Methods

    public AuxInfo getAuxInfo() {
        return AuxInfoObject;
    }

    public float getCode() {
        return code;
    }

    public float getFinalResult() {
        return finalResult;
    }

    public String getMessage() {
        return message;
    }

    public String getRequestId() {
        return requestId;
    }

    public float getResultType() {
        return resultType;
    }

    public String getRiskDescription() {
        return riskDescription;
    }

    public RiskDetail getRiskDetail() {
        return RiskDetailObject;
    }

    public String getRiskLabel1() {
        return riskLabel1;
    }

    public String getRiskLabel2() {
        return riskLabel2;
    }

    public String getRiskLabel3() {
        return riskLabel3;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    // Setter Methods

    public void setAuxInfo( AuxInfo auxInfoObject ) {
        this.AuxInfoObject = auxInfoObject;
    }

    public void setCode( float code ) {
        this.code = code;
    }

    public void setFinalResult( float finalResult ) {
        this.finalResult = finalResult;
    }

    public void setMessage( String message ) {
        this.message = message;
    }

    public void setRequestId( String requestId ) {
        this.requestId = requestId;
    }

    public void setResultType( float resultType ) {
        this.resultType = resultType;
    }

    public void setRiskDescription( String riskDescription ) {
        this.riskDescription = riskDescription;
    }

    public void setRiskDetail( RiskDetail riskDetailObject ) {
        this.RiskDetailObject = riskDetailObject;
    }

    public void setRiskLabel1( String riskLabel1 ) {
        this.riskLabel1 = riskLabel1;
    }

    public void setRiskLabel2( String riskLabel2 ) {
        this.riskLabel2 = riskLabel2;
    }

    public void setRiskLabel3( String riskLabel3 ) {
        this.riskLabel3 = riskLabel3;
    }

    public void setRiskLevel( String riskLevel ) {
        this.riskLevel = riskLevel;
    }
}
class RiskDetail {


    // Getter Methods



    // Setter Methods


}
class AuxInfo {


    // Getter Methods



    // Setter Methods


}

