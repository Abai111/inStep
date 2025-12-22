package com.aba1.photoweb.controller;

import com.aba1.entity.po.OrderInfo;
import com.aba1.entity.po.PhotoFinal;
import com.aba1.entity.po.WantedInfo;
import com.aba1.entity.query.PhotoFinalQuery;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.photoweb.utils.FileUploadUtil;
import com.aba1.service.OrderInfoService;
import com.aba1.service.PhotoFinalService;
import com.aba1.service.WantedInfoService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * Controller
 */
@RestController("photoFinalController")
@RequestMapping("/photoFinal")
public class PhotoFinalController extends ABaseController {

    @Resource
    private PhotoFinalService photoFinalService;

    @Resource
    private OrderInfoService orderInfoService;

    @Resource
    private WantedInfoService wantedInfoService;

    @Resource
    private FileUploadUtil fileUploadUtil;

    /**
     * 根据条件分页查询
     */
    @RequestMapping("/loadDataList")
    public ResponseVO loadDataList(PhotoFinalQuery query) {
        return getSuccessResponseVO(photoFinalService.findListByPage(query));
    }

    /**
     * 新增
     */
    @RequestMapping("/add")
    public ResponseVO add(PhotoFinal bean) {
        photoFinalService.add(bean);
        return getSuccessResponseVO(null);
    }

    /**
     * 批量新增
     */
    @RequestMapping("/addBatch")
    public ResponseVO addBatch(@RequestBody List<PhotoFinal> listBean) {
        photoFinalService.addBatch(listBean);
        return getSuccessResponseVO(null);
    }

    /**
     * 批量新增/修改
     */
    @RequestMapping("/addOrUpdateBatch")
    public ResponseVO addOrUpdateBatch(@RequestBody List<PhotoFinal> listBean) {
        photoFinalService.addBatch(listBean);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据PhotoId查询对象
     */
    @RequestMapping("/getPhotoFinalByPhotoId")
    public ResponseVO getPhotoFinalByPhotoId(Integer photoId) {
        return getSuccessResponseVO(photoFinalService.getPhotoFinalByPhotoId(photoId));
    }

    /**
     * 根据PhotoId修改对象
     */
    @RequestMapping("/updatePhotoFinalByPhotoId")
    public ResponseVO updatePhotoFinalByPhotoId(PhotoFinal bean, Integer photoId) {
        photoFinalService.updatePhotoFinalByPhotoId(bean, photoId);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据PhotoId删除
     */
    @RequestMapping("/deletePhotoFinalByPhotoId")
    public ResponseVO deletePhotoFinalByPhotoId(Integer photoId) {
        photoFinalService.deletePhotoFinalByPhotoId(photoId);
        return getSuccessResponseVO(null);
    }

    /**
     * 上传成片（摄影师）
     */
    @RequestMapping("/uploadPhotoFinal")
    public ResponseVO uploadPhotoFinal(@RequestParam("orderId") Long orderId,
                                       @RequestParam("file") MultipartFile file) {
        OrderInfo orderInfo = orderInfoService.getOrderInfoByOrderId(orderId);
        if (orderInfo == null) {
            return getServerErrorResponseVO("订单不存在");
        }

        // 填充needType字段
        if (orderInfo.getWantedId() != null) {
            WantedInfo wantedInfo = wantedInfoService.getWantedInfoByWantedId(orderInfo.getWantedId());
            if (wantedInfo != null) {
                orderInfo.setNeedType(wantedInfo.getNeedType());
            }
        }
        if (orderInfo.getOrderStatus() != 1 && orderInfo.getOrderStatus() != 2) {
            return getServerErrorResponseVO("订单状态不正确，只有待拍摄或已拍摄状态才能上传成片");
        }

        // 验证当前用户是否是摄影师
        Integer currentUserId = getTokenUserInfoDto().getUserId();
        boolean isPhotographer = false;

        // needType: 0=需要模特（摄影发布），1=需要摄影（模特发布）
        if (orderInfo.getNeedType() != null && orderInfo.getNeedType() == 0) {
            // needType=0：postId是摄影师
            isPhotographer = currentUserId.equals(orderInfo.getPostId());
        } else if (orderInfo.getNeedType() != null && orderInfo.getNeedType() == 1) {
            // needType=1：receiverId是摄影师
            isPhotographer = currentUserId.equals(orderInfo.getReceiverId());
        } else {
            // 兼容旧数据
            isPhotographer = currentUserId.equals(orderInfo.getPostId());
        }

        if (!isPhotographer) {
            return getServerErrorResponseVO("只有摄影师可以上传成片");
        }

        // 上传文件到本地
        String filePath;
        try {
            filePath = fileUploadUtil.uploadPhotoFinal(file);
        } catch (Exception e) {
            return getServerErrorResponseVO("文件上传失败：" + e.getMessage());
        }

        PhotoFinal photoFinal = new PhotoFinal();
        photoFinal.setOrderId(orderId);
        photoFinal.setFilePath(filePath);
        photoFinal.setUploadTime(new Date());
        photoFinalService.add(photoFinal);

        return getSuccessResponseVO(photoFinal);
    }

    /**
     * 获取订单的所有成片
     */
    @RequestMapping("/getPhotoFinalsByOrderId")
    public ResponseVO getPhotoFinalsByOrderId(@RequestParam("orderId") Long orderId) {
        OrderInfo orderInfo = orderInfoService.getOrderInfoByOrderId(orderId);
        if (orderInfo == null) {
            return getServerErrorResponseVO("订单不存在");
        }

        Integer currentUserId = getTokenUserInfoDto().getUserId();
        if (!currentUserId.equals(orderInfo.getPostId()) && !currentUserId.equals(orderInfo.getReceiverId())) {
            return getServerErrorResponseVO("无权查看该订单的成片");
        }

        PhotoFinalQuery query = new PhotoFinalQuery();
        query.setOrderId(orderId);
        query.setOrderBy("upload_time DESC");
        List<PhotoFinal> photoFinals = photoFinalService.findListByParam(query);

        return getSuccessResponseVO(photoFinals);
    }
}