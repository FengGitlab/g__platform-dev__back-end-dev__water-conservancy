package lab.s2jh.core.fileupload;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class FileUploadProgessMessage implements Serializable {
    /**
     *
     */
    private static final long serialVersionUID = 3859113026731983118L;
    //已上传大小
    private Long fileUploadSize;
    //文件总大小
    private long fileTotalSize;
    //反馈信息
    private String Message;
    //上传状态
    private String flag;

}
