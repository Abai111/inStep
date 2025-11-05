package com.aba1.photoweb.websocket.netty;

import com.aba1.entity.config.AppConfig;
import com.aba1.photoweb.websocket.netty.Handler.HeartBeatHandler;
import com.aba1.photoweb.websocket.netty.Handler.TokenValidationHandler;
import com.aba1.photoweb.websocket.netty.Handler.WebSocketHandler;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;

@Component
@Slf4j
public class NettyWebSocketStarter implements Runnable {

    /**
     * boss线程组，负责接收客户端连接
     */
    private EventLoopGroup bossGroup = new NioEventLoopGroup();
    /**
     * worker线程组，负责处理连接中的数据
     */
    private EventLoopGroup workerGroup = new NioEventLoopGroup();

    @Resource
    private AppConfig appConfig;

    @Resource
    private TokenValidationHandler tokenValidationHandler;

    @Resource
    private WebSocketHandler webSocketHandler;

    @Override
    public void run() {
        try {
            ServerBootstrap serverBootstrap = new ServerBootstrap();
            serverBootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new LoggingHandler(LogLevel.DEBUG))
                    .childHandler(new ChannelInitializer<Channel>() {
                        @Override
                        protected void initChannel(Channel channel) throws Exception {
                            ChannelPipeline channelPipeline = channel.pipeline();
                            /**
                             * 添加http服务器编解码器,对http请求和响应进行编解码
                             */
                            channelPipeline.addLast(new HttpServerCodec());
                            /**
                             * 添加http的聚合器，用于将http消息转换为FullHttpRequest或FullHttpResponse
                             */
                            channelPipeline.addLast(new HttpObjectAggregator(64 * 1024));
                            /**
                             * 添加空闲状态处理器，用于检测连接是否空闲
                             * int readerIdleTimeSeconds: 读取空闲时间，单位秒
                             * int writerIdleTimeSeconds: 写入空闲时间，单位秒
                             * int allIdleTimeSeconds: 所有空闲时间，单位秒
                             */
                            channelPipeline.addLast(new IdleStateHandler(6, 0, 0));
                            /**
                             * 添加心跳处理器，用于检测连接是否心跳
                             */
                            channelPipeline.addLast(new HeartBeatHandler());
                            /**
                             * 添加鉴权处理器，用于验证连接是否合法，token校验
                             * 拦截channelRead事件
                             */
                            channelPipeline.addLast(tokenValidationHandler);
                            /**
                             * 添加websocket协议处理器，用于处理websocket协议
                             * String websocketPath,  websocket路径，用于匹配连接请求
                             * String subprotocols, 子协议，用于协商使用的协议
                             * boolean allowExtensions, 是否允许扩展
                             * int maxFrameSize, 最大帧大小 6553
                             * boolean allowMaskMismatch, 是否允许掩码不匹配
                             * boolean checkStartsWith, 是否检查以指定字符串开头
                             * long handshakeTimeoutMillis, 握手超时时间，单位毫秒
                             */
                            channelPipeline.addLast(new WebSocketServerProtocolHandler("/ws", null, true, 64 * 1024, true, true, 10000));

                            channelPipeline.addLast(webSocketHandler);
                        }
                    });
            Channel channel = serverBootstrap.bind(appConfig.getWsPort()).sync().channel();
            log.info("Netty服务启动成功，端口：{}", appConfig.getWsPort());
            channel.closeFuture().sync();
        } catch (Exception e) {
            log.error("NettyWebSocketStarter启动失败", e);
        } finally {
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }

    @PreDestroy
    public void close() {
        bossGroup.shutdownGracefully();
        workerGroup.shutdownGracefully();
    }
}
