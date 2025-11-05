package com.aba1.photoweb.websocket.netty.Handler;

import com.aba1.component.RedisComponent;
import com.aba1.entity.dto.TokenUserInfoDto;
import com.aba1.photoweb.websocket.netty.ChannelContextUtils;
import com.aba1.utils.StringTools;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import io.netty.util.CharsetUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
@Slf4j
@ChannelHandler.Sharable
public class TokenValidationHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private ChannelContextUtils channelContextUtils;

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, FullHttpRequest fullHttpRequest) throws Exception {
        String uri = fullHttpRequest.uri();
        QueryStringDecoder stringDecoder = new QueryStringDecoder(uri);
        List<String> tokenList = stringDecoder.parameters().get("token");
        if (tokenList == null || tokenList.isEmpty()) {
            sendErrorResponse(channelHandlerContext);
            return;
        }
        String token = tokenList.get(0);
        TokenUserInfoDto tokenUserInfoDto = checkToken(token);
        if (tokenUserInfoDto == null) {
            log.error("token无效:{}", token);
            sendErrorResponse(channelHandlerContext);
            return;
        }
        //token有效，继续处理
        channelHandlerContext.fireChannelRead(fullHttpRequest.retain());
        //将channel与用户绑定
        channelContextUtils.addContext(String.valueOf(tokenUserInfoDto.getUserId()), channelHandlerContext.channel());

    }

    private TokenUserInfoDto checkToken(String token) {
        if (StringTools.isEmpty(token)) {
            return null;
        }
        return redisComponent.getTokenInfo(token);

    }

    private void sendErrorResponse(ChannelHandlerContext channelHandlerContext) {
        FullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.FORBIDDEN, Unpooled.copiedBuffer("token无效", CharsetUtil.UTF_8));
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/plain;charset=UTF-8");
        response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
        channelHandlerContext.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
    }


}
