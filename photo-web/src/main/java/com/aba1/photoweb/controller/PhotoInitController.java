package com.aba1.photoweb.controller;

import com.aba1.entity.po.OrderInfo;
import com.aba1.entity.po.PhotoInit;
import com.aba1.entity.po.WantedInfo;
import com.aba1.entity.query.PhotoInitQuery;
import com.aba1.entity.vo.ResponseVO;
import com.aba1.photoweb.utils.FileUploadUtil;
import com.aba1.service.OrderInfoService;
import com.aba1.service.PhotoInitService;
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
@RestController("photoInitController")
@RequestMapping("/photoInit")
public class PhotoInitController extends ABaseController {

    @Resource
    private PhotoInitService photoInitService;

    @Resource
    private OrderInfoService orderInfoService;

    @Resource
    private WantedInfoService wantedInfoService;

    @Resource
    private FileUploadUtil fileUploadUtil;

    /**
     * 新增
     */
    @RequestMapping("/add")
    public ResponseVO add(PhotoInit bean) {
        photoInitService.add(bean);
        return getSuccessResponseVO(null);
    }

    /**
     * 批量新增/修改
     */
    @RequestMapping("/addOrUpdateBatch")
    public ResponseVO addOrUpdateBatch(@RequestBody List<PhotoInit> listBean) {
        photoInitService.addBatch(listBean);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据PhotoId查询对象
     */
    @RequestMapping("/getPhotoInitByPhotoId")
    public ResponseVO getPhotoInitByPhotoId(Integer photoId) {
        return getSuccessResponseVO(photoInitService.getPhotoInitByPhotoId(photoId));
    }

    /**
     * 根据PhotoId修改对象
     */
    @RequestMapping("/updatePhotoInitByPhotoId")
    public ResponseVO updatePhotoInitByPhotoId(PhotoInit bean, Integer photoId) {
        photoInitService.updatePhotoInitByPhotoId(bean, photoId);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据PhotoId删除
     */
    @RequestMapping("/deletePhotoInitByPhotoId")
    public ResponseVO deletePhotoInitByPhotoId(Integer photoId) {
        photoInitService.deletePhotoInitByPhotoId(photoId);
        return getSuccessResponseVO(null);
    }

    /**
     * 上传底片（摄影师）
     *
     * @param orderId 订单ID
     * @param file    底片文件
     */
    @RequestMapping("/uploadPhotoInit")
    public ResponseVO uploadPhotoInit(@RequestParam("orderId") Long orderId,
                                      @RequestParam("file") MultipartFile file) {
        // 验证订单状态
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
            return getServerErrorResponseVO("订单状态不正确，只有待拍摄或已拍摄状态才能上传底片");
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
            return getServerErrorResponseVO("只有摄影师可以上传底片");
        }

        // 上传文件到本地
        String filePath;
        try {
            filePath = fileUploadUtil.uploadPhotoInit(file);
        } catch (Exception e) {
            return getServerErrorResponseVO("文件上传失败：" + e.getMessage());
        }

        // 保存底片记录
        PhotoInit photoInit = new PhotoInit();
        photoInit.setOrderId(orderId);
        photoInit.setFilePath(filePath);
        photoInit.setIsSelected(0);  // 默认未选中
        photoInit.setUploadTime(new Date());
        photoInitService.add(photoInit);

        // 如果是第一次上传底片（订单状态为1），更新订单状态为2（已拍摄）
        if (orderInfo.getOrderStatus() == 1) {
            OrderInfo updateOrder = new OrderInfo();
            updateOrder.setOrderStatus(2);  // 2：已拍摄
            orderInfoService.updateOrderInfoByOrderId(updateOrder, orderId);
        }

        return getSuccessResponseVO(photoInit);
    }

    /**
     * 获取订单的所有底片（模特和摄影师都可以查看）
     */
    @RequestMapping("/getPhotoInitsByOrderId")
    public ResponseVO getPhotoInitsByOrderId(@RequestParam("orderId") Long orderId) {
        // 验证订单存在
        OrderInfo orderInfo = orderInfoService.getOrderInfoByOrderId(orderId);
        if (orderInfo == null) {
            return getServerErrorResponseVO("订单不存在");
        }

        // 验证当前用户是否是订单相关人员
        Integer currentUserId = getTokenUserInfoDto().getUserId();
        if (!currentUserId.equals(orderInfo.getPostId()) && !currentUserId.equals(orderInfo.getReceiverId())) {
            return getServerErrorResponseVO("无权查看该订单的底片");
        }

        // 查询底片列表
        PhotoInitQuery query = new PhotoInitQuery();
        query.setOrderId(orderId);
        query.setOrderBy("upload_time DESC");
        List<PhotoInit> photoInits = photoInitService.findListByParam(query);

        return getSuccessResponseVO(photoInits);
    }

    /**
     * 模特选择底片
     */
    @RequestMapping("/selectPhotoInits")
    public ResponseVO selectPhotoInits(@RequestParam("orderId") Long orderId,
                                       @RequestBody List<Integer> photoIds) {
        // 验证订单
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
            return getServerErrorResponseVO("订单状态不正确，只有待拍摄或已拍摄状态才能选择底片");
        }

        // 验证当前用户是否是模特
        Integer currentUserId = getTokenUserInfoDto().getUserId();
        boolean isModel = false;

        // needType: 0=需要模特（摄影发布），1=需要摄影（模特发布）
        if (orderInfo.getNeedType() != null && orderInfo.getNeedType() == 0) {
            // needType=0：receiverId是模特
            isModel = currentUserId.equals(orderInfo.getReceiverId());
        } else if (orderInfo.getNeedType() != null && orderInfo.getNeedType() == 1) {
            // needType=1：postId是模特
            isModel = currentUserId.equals(orderInfo.getPostId());
        } else {
            // 兼容旧数据
            isModel = currentUserId.equals(orderInfo.getReceiverId());
        }

        if (!isModel) {
            return getServerErrorResponseVO("只有模特可以选择底片");
        }

        // 更新选中状态
        for (Integer photoId : photoIds) {
            PhotoInit photoInit = new PhotoInit();
            photoInit.setIsSelected(1);
            photoInitService.updatePhotoInitByPhotoId(photoInit, photoId);
        }

        return getSuccessResponseVO(null);
    }
}