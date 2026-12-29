package lab.s2jh.core.fileupload;

import org.apache.commons.fileupload.ProgressListener;

import javax.servlet.http.HttpSession;

public class FileUploadProgressListener implements ProgressListener {
    private HttpSession session;

    public FileUploadProgressListener() {

    }

    public FileUploadProgressListener(HttpSession session) {
        this.session = session;
        FileUploadProgessMessage filemessage = new FileUploadProgessMessage();
        session.setAttribute("filemessage", filemessage);
    }

    @Override
    public void update(long pBytesRead, long pContentLength, int pItems) {
        // TODO Auto-generated method stub
        FileUploadProgessMessage filemessage = (FileUploadProgessMessage) session.getAttribute("filemessage");
        filemessage.setFileTotalSize(pContentLength / 10000);
        filemessage.setFileUploadSize(pBytesRead / 10000);
        session.setAttribute("filemessage", filemessage);
    }

}
