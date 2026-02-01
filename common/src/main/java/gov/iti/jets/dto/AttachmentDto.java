package gov.iti.jets.dto;

import java.io.Serializable;

public class AttachmentDto implements Serializable {
    private Long senderId;
    private byte[] bytesArr;
    private String fileName;
    private String mimeType;

    public AttachmentDto(Long id, String name, String mime, byte[] bytes){
        senderId = id;
        fileName = name;
        mimeType = mime;
        bytesArr = bytes;
    }

    public void setSenderId(Long id){
        senderId = id;
    }
    public Long getSenderId(){
        return senderId;
    }

    public void setBytesArr(byte[] arr){
        bytesArr = arr;
    }
    public byte[] getBytesArr(){
        return bytesArr;
    }

    public void setFileName(String name){
        fileName = name;
    }
    public String getFileName(){
        return fileName;
    }

    public void setMimeType(String mimeType){
        this.mimeType = mimeType;
    }
    public String getMimeType(){
        return mimeType;
    }

}
