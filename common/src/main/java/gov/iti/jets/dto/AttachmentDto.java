package gov.iti.jets.dto;

import java.io.Serializable;

public class AttachmentDto implements Serializable {
    private Long senderId;
    private String receiverPhone;
    private byte[] bytesArr;

    public void setSenderId(Long id){
        senderId = id;
    }
    public Long getSenderId(){
        return senderId;
    }

    public void setReceiverPhone(String phone){
        receiverPhone = phone;
    }
    public String getReceiverPhone(){
        return receiverPhone;
    }

    public void setBytesArr(byte[] arr){
        bytesArr = arr;
    }
    public byte[] getBytesArr(){
        return bytesArr;
    }
}
