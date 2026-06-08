package com.crowdfunding.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * POJO-модель таблицы crowdfunding.projects
 */
public class Project {
    private int projectId;
    private int authorId;
    private String title;
    private String description;
    private String videoPresentation;
    private BigDecimal targetAmount;
    private LocalDateTime startDate;
    private LocalDateTime endDate;

    // Конструктор для создания нового проекта
    public Project(int authorId, String title, String description,
                   String videoPresentation, BigDecimal targetAmount,
                   LocalDateTime startDate, LocalDateTime endDate) {
        this.authorId = authorId;
        this.title = title;
        this.description = description;
        this.videoPresentation = videoPresentation;
        this.targetAmount = targetAmount;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    // Конструктор для чтения из БД
    public Project(int projectId, int authorId, String title, String description,
                   String videoPresentation, BigDecimal targetAmount,
                   LocalDateTime startDate, LocalDateTime endDate) {
        this.projectId = projectId;
        this.authorId = authorId;
        this.title = title;
        this.description = description;
        this.videoPresentation = videoPresentation;
        this.targetAmount = targetAmount;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getProjectId()                          { return projectId; }
    public void setProjectId(int projectId)            { this.projectId = projectId; }
    public int getAuthorId()                           { return authorId; }
    public void setAuthorId(int authorId)              { this.authorId = authorId; }
    public String getTitle()                           { return title; }
    public void setTitle(String title)                 { this.title = title; }
    public String getDescription()                     { return description; }
    public void setDescription(String description)     { this.description = description; }
    public String getVideoPresentation()               { return videoPresentation; }
    public void setVideoPresentation(String v)         { this.videoPresentation = v; }
    public BigDecimal getTargetAmount()                { return targetAmount; }
    public void setTargetAmount(BigDecimal amount)     { this.targetAmount = amount; }
    public LocalDateTime getStartDate()                { return startDate; }
    public void setStartDate(LocalDateTime startDate)  { this.startDate = startDate; }
    public LocalDateTime getEndDate()                  { return endDate; }
    public void setEndDate(LocalDateTime endDate)      { this.endDate = endDate; }

    @Override
    public String toString() {
        return String.format("Project{id=%d, authorId=%d, title='%s', targetAmount=%s}",
                projectId, authorId, title, targetAmount);
    }
}
