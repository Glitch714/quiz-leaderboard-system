package com.vhs.quiz.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiResponse {
    private String regNo;
    private int pollIndex;
    private int totalPolls;
    private List<Event> events;

    public String getRegNo() {
        return regNo;
    }
    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public int getPollIndex() {
        return pollIndex;
    }
    public void setPollIndex(int pollIndex) {
        this.pollIndex = pollIndex;
    }

    public int getTotalPolls() {
        return totalPolls;
    }
    public void setTotalPolls(int totalPolls) {
        this.totalPolls = totalPolls;
    }

    public List<Event> getEvents() {
        return events;
    }
    public void setEvents(List<Event> events) {
        this.events = events;
    }
}
