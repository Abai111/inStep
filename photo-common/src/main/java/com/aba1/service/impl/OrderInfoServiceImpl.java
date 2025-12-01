package com.aba1.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import com.aba1.entity.enums.PageSize;
import com.aba1.entity.query.OrderInfoQuery;
import com.aba1.entity.po.OrderInfo;
import com.aba1.entity.vo.PaginationResultVO;
import com.aba1.entity.query.SimplePage;
import com.aba1.mappers.OrderInfoMapper;
import com.aba1.service.OrderInfoService;
import com.aba1.utils.StringTools;


/**
 * 订单表 业务接口实现
 */
@Service("orderInfoService")
public class OrderInfoServiceImpl implements OrderInfoService {

    @Resource
    private OrderInfoMapper<OrderInfo, OrderInfoQuery> orderInfoMapper;

    /**
     * 根据条件查询列表
     */
    @Override
    public List<OrderInfo> findListByParam(OrderInfoQuery param) {
        return this.orderInfoMapper.selectList(param);
    }

    /**
     * 根据条件查询列表
     */
    @Override
    public Integer findCountByParam(OrderInfoQuery param) {
        return this.orderInfoMapper.selectCount(param);
    }

    /**
     * 分页查询方法
     */
    @Override
    public PaginationResultVO<OrderInfo> findListByPage(OrderInfoQuery param) {
        int count = this.findCountByParam(param);
        int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

        SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
        param.setSimplePage(page);
        List<OrderInfo> list = this.findListByParam(param);
        PaginationResultVO<OrderInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
        return result;
    }

    /**
     * 新增
     */
    @Override
    public Integer add(OrderInfo bean) {
        return this.orderInfoMapper.insert(bean);
    }

    /**
     * 批量新增
     */
    @Override
    public Integer addBatch(List<OrderInfo> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.orderInfoMapper.insertBatch(listBean);
    }

    /**
     * 批量新增或者修改
     */
    @Override
    public Integer addOrUpdateBatch(List<OrderInfo> listBean) {
        if (listBean == null || listBean.isEmpty()) {
            return 0;
        }
        return this.orderInfoMapper.insertOrUpdateBatch(listBean);
    }

    /**
     * 多条件更新
     */
    @Override
    public Integer updateByParam(OrderInfo bean, OrderInfoQuery param) {
        StringTools.checkParam(param);
        return this.orderInfoMapper.updateByParam(bean, param);
    }

    /**
     * 多条件删除
     */
    @Override
    public Integer deleteByParam(OrderInfoQuery param) {
        StringTools.checkParam(param);
        return this.orderInfoMapper.deleteByParam(param);
    }

    /**
     * 根据OrderId获取对象
     */
    @Override
    public OrderInfo getOrderInfoByOrderId(Integer orderId) {
        return this.orderInfoMapper.selectByOrderId(orderId);
    }

    /**
     * 根据OrderId修改
     */
    @Override
    public Integer updateOrderInfoByOrderId(OrderInfo bean, Integer orderId) {
        return this.orderInfoMapper.updateByOrderId(bean, orderId);
    }

    /**
     * 根据OrderId删除
     */
    @Override
    public Integer deleteOrderInfoByOrderId(Integer orderId) {
        return this.orderInfoMapper.deleteByOrderId(orderId);
    }
}