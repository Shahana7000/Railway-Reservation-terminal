package com.shahana.railway.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Route {

    private String routeId;
    private Station source;
    private Station destination;
    private List<Station> stops;
    private double distanceKm;

    public Route() {
        this.stops = new ArrayList<>();
    }

    public Route(String routeId, Station source, Station destination, double distanceKm) {
        this.routeId = routeId;
        this.source = source;
        this.destination = destination;
        this.stops = new ArrayList<>();
        this.distanceKm = distanceKm;
    }

    public Route(String routeId, Station source, Station destination, List<Station> stops, double distanceKm) {
        this.routeId = routeId;
        this.source = source;
        this.destination = destination;
        this.stops = stops == null ? new ArrayList<>() : new ArrayList<>(stops);
        this.distanceKm = distanceKm;
    }

    public String getRouteId() {
        return routeId;
    }

    public void setRouteId(String routeId) {
        this.routeId = routeId;
    }

    public Station getSource() {
        return source;
    }

    public void setSource(Station source) {
        this.source = source;
    }

    public Station getDestination() {
        return destination;
    }

    public void setDestination(Station destination) {
        this.destination = destination;
    }

    public List<Station> getStops() {
        return Collections.unmodifiableList(stops);
    }

    public void setStops(List<Station> stops) {
        this.stops = stops == null ? new ArrayList<>() : new ArrayList<>(stops);
    }

    public void addStop(Station station) {
        if (station != null && !stops.contains(station)) {
            stops.add(station);
        }
    }

    public boolean removeStop(Station station) {
        return stops.remove(station);
    }

    public boolean containsStation(Station station) {
        if (station == null) {
            return false;
        }
        return station.equals(source) || station.equals(destination) || stops.contains(station);
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public String getRouteSummary() {
        String from = source != null ? source.toString() : "N/A";
        String to = destination != null ? destination.toString() : "N/A";
        return from + " -> " + to;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Route)) {
            return false;
        }
        Route other = (Route) obj;
        return Objects.equals(routeId, other.routeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(routeId);
    }

    @Override
    public String toString() {
        return "Route{"
                + "routeId='" + routeId + '\''
                + ", path='" + getRouteSummary() + '\''
                + ", stops=" + stops.size()
                + ", distanceKm=" + distanceKm
                + '}';
    }
}
