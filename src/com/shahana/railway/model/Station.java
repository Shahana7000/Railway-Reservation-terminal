package com.shahana.railway.model;

import java.util.Objects;

public class Station {

    private String stationId;
    private String stationCode;
    private String stationName;
    private String city;
    private String state;

    public Station() {
    }

    public Station(String stationId, String stationCode, String stationName, String city, String state) {
        this.stationId = stationId;
        setStationCode(stationCode);
        this.stationName = stationName;
        this.city = city;
        this.state = state;
    }

    public String getStationId() {
        return stationId;
    }

    public void setStationId(String stationId) {
        this.stationId = stationId;
    }

    public String getStationCode() {
        return stationCode;
    }

    public void setStationCode(String stationCode) {
        this.stationCode = stationCode == null ? null : stationCode.trim().toUpperCase();
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Station)) {
            return false;
        }
        Station other = (Station) obj;
        return Objects.equals(stationCode, other.stationCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stationCode);
    }

    @Override
    public String toString() {
        return stationName + " (" + stationCode + ")";
    }
}
