package com.hit.model;

public class BidDocument {
    private long id;
    private long bidId;
    private String docCode;
    private String fileName;
    private String storedName;
    private String mimeType;
    private long sizeBytes;
    private String uploadedAt;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getBidId() { return bidId; }
    public void setBidId(long bidId) { this.bidId = bidId; }
    public String getDocCode() { return docCode; }
    public void setDocCode(String docCode) { this.docCode = docCode; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getStoredName() { return storedName; }
    public void setStoredName(String storedName) { this.storedName = storedName; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
    public long getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(long sizeBytes) { this.sizeBytes = sizeBytes; }
    public String getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(String uploadedAt) { this.uploadedAt = uploadedAt; }
}