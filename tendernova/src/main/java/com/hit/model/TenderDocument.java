package com.hit.model;

public class TenderDocument {
    private long id;
    private long tenderId;
    private String fileName;
    private String storedName;
    private String mimeType;
    private long sizeBytes;
    private int version;
    private String uploadedAt;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getTenderId() { return tenderId; }
    public void setTenderId(long tenderId) { this.tenderId = tenderId; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getStoredName() { return storedName; }
    public void setStoredName(String storedName) { this.storedName = storedName; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
    public long getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(long sizeBytes) { this.sizeBytes = sizeBytes; }
    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }
    public String getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(String uploadedAt) { this.uploadedAt = uploadedAt; }
}