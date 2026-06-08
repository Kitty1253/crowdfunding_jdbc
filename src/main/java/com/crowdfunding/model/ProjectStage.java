package com.crowdfunding.model;

import java.time.LocalDate;

/**
 * POJO-модель таблицы crowdfunding.project_stages
 */
public class ProjectStage {
    private int stageId;
    private int projectId;
    private String title;
    private LocalDate stageDate;
    private String status;
    private String report;

    public ProjectStage(int projectId, String title, LocalDate stageDate,
                        String status, String report) {
        this.projectId = projectId;
        this.title = title;
        this.stageDate = stageDate;
        this.status = status;
        this.report = report;
    }

    public ProjectStage(int stageId, int projectId, String title, LocalDate stageDate,
                        String status, String report) {
        this.stageId = stageId;
        this.projectId = projectId;
        this.title = title;
        this.stageDate = stageDate;
        this.status = status;
        this.report = report;
    }

    public int getStageId()                      { return stageId; }
    public void setStageId(int stageId)          { this.stageId = stageId; }
    public int getProjectId()                    { return projectId; }
    public void setProjectId(int projectId)      { this.projectId = projectId; }
    public String getTitle()                     { return title; }
    public void setTitle(String title)           { this.title = title; }
    public LocalDate getStageDate()              { return stageDate; }
    public void setStageDate(LocalDate d)        { this.stageDate = d; }
    public String getStatus()                    { return status; }
    public void setStatus(String status)         { this.status = status; }
    public String getReport()                    { return report; }
    public void setReport(String report)         { this.report = report; }

    @Override
    public String toString() {
        return String.format("Stage{id=%d, projectId=%d, title='%s', status='%s', date=%s}",
                stageId, projectId, title, status, stageDate);
    }
}
