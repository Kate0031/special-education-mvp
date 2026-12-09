package com.specialed.assistant.api.aireport;

import java.time.LocalDate;

/**
 * MyBatis 结果映射实体（需要有 setter，不能用 record）
 */
public final class AiReportEntities {
    private AiReportEntities() {
    }

    public static class BehaviorStat {
        private String behaviorCode;
        private String behaviorLabel;
        private long count;

        public String getBehaviorCode() { return behaviorCode; }
        public void setBehaviorCode(String v) { this.behaviorCode = v; }
        public String getBehaviorLabel() { return behaviorLabel; }
        public void setBehaviorLabel(String v) { this.behaviorLabel = v; }
        public long getCount() { return count; }
        public void setCount(long v) { this.count = v; }
    }

    public static class BehaviorRecordRow {
        private Long recordId;
        private String behaviorLabel;
        private Integer durationMinutes;
        private String functionCode;
        private String courseLabel;
        private String environmentLabel;
        private LocalDate recordDate;
        private Boolean hasDetail;     // 是否有ABC详录（detail_saved = TRUE）
        private String antecedentTags;
        private String consequenceTags;
        private String subBehaviorLabel;

        public Long getRecordId() { return recordId; }
        public void setRecordId(Long v) { this.recordId = v; }
        public String getBehaviorLabel() { return behaviorLabel; }
        public void setBehaviorLabel(String v) { this.behaviorLabel = v; }
        public Integer getDurationMinutes() { return durationMinutes; }
        public void setDurationMinutes(Integer v) { this.durationMinutes = v; }
        public String getFunctionCode() { return functionCode; }
        public void setFunctionCode(String v) { this.functionCode = v; }
        public String getCourseLabel() { return courseLabel; }
        public void setCourseLabel(String v) { this.courseLabel = v; }
        public String getEnvironmentLabel() { return environmentLabel; }
        public void setEnvironmentLabel(String v) { this.environmentLabel = v; }
        public LocalDate getRecordDate() { return recordDate; }
        public void setRecordDate(LocalDate v) { this.recordDate = v; }
        public Boolean getHasDetail() { return hasDetail; }
        public void setHasDetail(Boolean v) { this.hasDetail = v; }
        public String getAntecedentTags() { return antecedentTags; }
        public void setAntecedentTags(String v) { this.antecedentTags = v; }
        public String getConsequenceTags() { return consequenceTags; }
        public void setConsequenceTags(String v) { this.consequenceTags = v; }
        public String getSubBehaviorLabel() { return subBehaviorLabel; }
        public void setSubBehaviorLabel(String v) { this.subBehaviorLabel = v; }
    }
}
