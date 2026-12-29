package lab.s2jh.core.fileupload;

import lab.s2jh.core.context.SpringContextHolder;
import lab.s2jh.core.web.filter.WebAppContextInitFilter;
import lab.s2jh.core.web.util.ServletUtils;
import lab.s2jh.support.service.DynamicConfigService;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;

/**
 * Servlet implementation class UploadVideo
 */
public class UploadVideoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    /**
     * @see HttpServlet#HttpServlet()
     */
    public UploadVideoServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

    public static String filepath(String name) {
        if (ServletUtils.staticFileUploadDir == null) {
            DynamicConfigService dynamicConfigService = SpringContextHolder.getBean(DynamicConfigService.class);
            ServletUtils.staticFileUploadDir = dynamicConfigService.getString("write_upload_file_dir");
            if (StringUtils.isBlank(ServletUtils.staticFileUploadDir)) {
                ServletUtils.staticFileUploadDir = WebAppContextInitFilter.getInitedWebContextRealPath();
            }
            if (ServletUtils.staticFileUploadDir.endsWith(File.separator)) {
                ServletUtils.staticFileUploadDir = ServletUtils.staticFileUploadDir.substring(0, ServletUtils.staticFileUploadDir.length() - 1);
            }

        }

        //简便的做法用UUID作为主键，每次上传都会创建文件对象和数据记录，便于管理，但是存在相同文件重复保存情况
        // String id = UidUtils.UID();

        //加上年月日分组处理，一方面便于直观看出上传文件日期信息以便批量处理，另一方面合理分组控制目录的个数和层级避免单一目录下文件过多
        DateTime now = new DateTime();
        StringBuilder sb = new StringBuilder();
        int year = now.getYear();
        sb.append("/" + year);
        String month = "";
        int monthOfYear = now.getMonthOfYear();
        if (monthOfYear < 10) {
            month = "0" + monthOfYear;
        } else {
            month = "" + monthOfYear;
        }
        String day = "";
        int dayOfMonth = now.getDayOfMonth();
        if (dayOfMonth < 10) {
            day = "0" + dayOfMonth;
        } else {
            day = "" + dayOfMonth;
        }
        sb.append("/" + month);
        sb.append("/" + day);
        //  Assert.notNull(id, "id is required to buildInstance");
        // sb.append("/" + id);

        String path = "/upload/" + sb + "/" + name;
        String fullPath = ServletUtils.staticFileUploadDir + path;
        return fullPath;
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
     * response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // TODO Auto-generated method stub
        response.getWriter().append("Served at: ").append(request.getContextPath());
    }

    /**
     * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse
     * response)
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        //	String path = request.getSession().getServletContext().getRealPath("/upload");
        DiskFileItemFactory factory = new DiskFileItemFactory();
        // 2、创建一个文件上传解析器
        ServletFileUpload upload = new ServletFileUpload(factory);
        // 设置单个文件的最大上传值
        upload.setFileSizeMax(15 * 1024 * 1024L);
        // 设置整个request的最大值
        upload.setSizeMax(15 * 1024 * 1024L);
        // 解决上传文件名的中文乱码
        upload.setHeaderEncoding("UTF-8");
        // 3、判断提交上来的数据是否是上传表单的数据
        if (!ServletFileUpload.isMultipartContent(request)) {
            return;
        }
        // 4、使用ServletFileUpload解析器解析上传数据，解析结果返回的是一个List<FileItem>集合，每一个FileItem对应一个Form表单的输入项
        List<FileItem> list = null;
        try {
            list = upload.parseRequest(request);
        } catch (FileUploadException e) {
            e.printStackTrace();
        }

        HashMap<String, String> map = new HashMap<String, String>();
        for (FileItem item : list) {
            if (item.isFormField()) {
                /**
                 * 表单数据
                 */
                String name = item.getFieldName();
                // 解决普通输入项的数据的中文乱码问题
                String value = item.getString("UTF-8");
                // value = new String(value.getBytes("iso8859-1"),"UTF-8");
                map.put(name, value);// 放入map集合
            } else {
                /**
                 * 文件上传
                 */

                //	File fileParent = new File(path + "/" + map.get("guid"));//以guid创建临时文件夹
                File fileParent = new File(filepath(map.get("guid")));
                if (!fileParent.exists()) {
                    fileParent.mkdir();
                }


                String filename = item.getName();
                if (filename == null || filename.trim().equals("")) {
                    continue;
                }
                // 注意：不同的浏览器提交的文件名是不一样的，有些浏览器提交上来的文件名是带有路径的，如：
                // c:\a\b\1.txt，而有些只是单纯的文件名，如：1.txt
                // 处理获取到的上传文件的文件名的路径部分，只保留文件名部分
                filename = filename.substring(filename.lastIndexOf("\\") + 1);

                //创建文件
                File file;
                if (map.get("chunks") != null) {
                    file = new File(fileParent, map.get("chunk"));
                } else {
                    file = new File(fileParent, "0");
                }

				/*int len;
				byte[] byt = new byte[4096];

				FileOutputStream outputStream = new FileOutputStream(file);
				while((len = item.getInputStream().read(byt))!=-1){
					outputStream.write(byt, 0, len);
				}
				outputStream.close();*/

                //copy
                FileUtils.copyInputStreamToFile(item.getInputStream(), file);
            }
        }
    }
}
