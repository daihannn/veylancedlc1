package ru.veylance.client.account;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.util.AttributeKey;
import io.netty.util.ReferenceCountUtil;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.ArrayDeque;
import java.util.Queue;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class ProxyChannelHandler extends ChannelDuplexHandler {
    public static final AttributeKey PROXY_ATTRIBUTE;
    public static final String HANDLER_NAME = "veylance_proxy";
    public static final ThreadLocal PROXY_OVERRIDE;
    private final ProxyHandshake handshake;
    private final Queue pendingWrites;
    private Object responseBuffer;
    private boolean handshakeComplete;

    public ProxyChannelHandler(ProxyManager.Proxy proxy, String destinationHost, int destinationPort) {
        this.pendingWrites = new ArrayDeque();
        this.handshake = new ProxyHandshake(proxy, destinationHost, destinationPort);
    }

    @Override
    public void channelActive(ChannelHandlerContext context) throws Exception {
        try {
            channelActiveImpl(this, context);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Override
    public void write(ChannelHandlerContext context_arg, Object message, ChannelPromise promise_arg) {
        Object instance = this;
        Object context = context_arg;
        Object promise = promise_arg;
        if (((ProxyChannelHandler)instance).handshakeComplete) {
            ((ChannelHandlerContext)context).write(message, (ChannelPromise)promise);
        } else {
            Queue pendingWrites = ((ProxyChannelHandler)instance).pendingWrites;
            ProxyChannelHandler.Pending pending = new ProxyChannelHandler.Pending(message, (ChannelPromise)promise);
            pendingWrites.add(pending);
        }
        }

    @Override
    public void flush(ChannelHandlerContext context_arg) {
        Object instance = this;
        Object context = context_arg;
        if (((ProxyChannelHandler)instance).handshakeComplete) {
            ((ChannelHandlerContext)context).flush();
        }
        }

    @Override
    public void channelRead(ChannelHandlerContext context_arg, Object message) {
        Object instance = this;
        Object context = context_arg;
        try {
            Object obj = instance;
            Object obj2 = context;
            if (!((ProxyChannelHandler)instance).handshakeComplete) {
                boolean obj3 = message instanceof ByteBuf;
                if (obj3) {
                    ByteBuf obj4 = (ByteBuf)message;
                    if (((ProxyChannelHandler)instance).responseBuffer == null) {
                        ByteBuf responseBuffer = ((ChannelHandlerContext)context).alloc().buffer();
                        ((ProxyChannelHandler)instance).responseBuffer = responseBuffer;
                    }

                    ((ByteBuf)((ProxyChannelHandler)instance).responseBuffer).writeBytes(obj4);
                    obj4.release();

                    try {
                        while (!((ProxyChannelHandler)obj).handshakeComplete) {
                            int obj5 = ((ByteBuf)((ProxyChannelHandler)obj).responseBuffer).readableBytes();
                            byte[] bytes = new byte[obj5];
                            Object responseBuffer2 = ((ProxyChannelHandler)obj).responseBuffer;
                            int i = ((ByteBuf)((ProxyChannelHandler)obj).responseBuffer).readerIndex();
                            ((ByteBuf)responseBuffer2).getBytes(i, bytes);
                            ProxyHandshake handshake = ((ProxyChannelHandler)obj).handshake;
                            int length = Array.getLength(bytes);
                            Object stepResult = ProxyHandshake.stepImpl(handshake, bytes, length);
                            ProxyHandshake.Step more = ProxyHandshake.Step.MORE;
                            if (stepResult == more) {
                                return;
                            }

                            Object responseBuffer3 = ((ProxyChannelHandler)obj).responseBuffer;
                            int consumedResult = ProxyHandshake.Step.consumedImpl(stepResult);
                            ((ByteBuf)responseBuffer3).skipBytes(consumedResult);
                            if (ProxyHandshake.Step.sendImpl(stepResult) != null) {
                                ByteBuf obj6 = Unpooled.wrappedBuffer((byte[])ProxyHandshake.Step.sendImpl(stepResult));
                                ((ChannelHandlerContext)obj2).writeAndFlush(obj6);
                            }

                            if (ProxyHandshake.Step.doneImpl(stepResult)) {
                                finishHandshakeImpl(obj, obj2);
                            }
                        }
                    } catch (Throwable failure) {
                        if (!(failure instanceof IOException ioEx)) {
                            throw Exceptions.rethrow(failure);
                        }

                        failHandshakeImpl(obj, obj2, ioEx);
                    }

                    return;
                }
            }

            ((ChannelHandlerContext)context).fireChannelRead(message);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    @Override
    public void handlerRemoved(ChannelHandlerContext context_arg) {
        Object instance = this;
        Object context = context_arg;
        Object obj = instance;
        if (((ProxyChannelHandler)instance).responseBuffer != null) {
            ((ByteBuf)((ProxyChannelHandler)instance).responseBuffer).release();
            ((ProxyChannelHandler)instance).responseBuffer = null;
        }

        while (true) {
            Object obj2 = ((ProxyChannelHandler)obj).pendingWrites.poll();
            ProxyChannelHandler.Pending pending = (ProxyChannelHandler.Pending)obj2;
            if (pending == null) {
                return;
            }

            ReferenceCountUtil.release(ProxyChannelHandler.Pending.messageImpl(pending));
            Object promiseResult = ProxyChannelHandler.Pending.promiseImpl(pending);
            IOException ioException = new IOException("Прокси: соединение закрыто");
            ((ChannelPromise)promiseResult).tryFailure(ioException);
        }
        }

    public void execStep963(ChannelHandlerContext channelHandlerContext) {
        try {
            super.channelActive(channelHandlerContext);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void channelActiveImpl(Object instance, Object context) throws Exception {
        try {
            Object obj = instance;
            Object obj2 = context;

            try {
                ByteBuf obj3 = Unpooled.wrappedBuffer((byte[])ProxyHandshake.startImpl(((ProxyChannelHandler)obj).handshake));
                ((ChannelHandlerContext)obj2).writeAndFlush(obj3);
            } catch (Throwable failure) {
                if (failure instanceof IOException ioEx) {
                    failHandshakeImpl(instance, context, ioEx);
                    return;
                }

                throw Exceptions.rethrow(failure);
            }

            ((ProxyChannelHandler)instance).execStep963((ChannelHandlerContext)context);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void failHandshakeImpl(Object instance, Object context, Object failure) {
        String message = ((IOException)failure).getMessage();
        String str = ("Прокси: " + message);
        IOException ioException = new IOException(str, (Throwable)failure);
        ((ChannelHandlerContext)context).fireExceptionCaught(ioException);
        ((ChannelHandlerContext)context).close();
    }

    public static void finishHandshakeImpl(Object instance, Object context) {
        Object obj = instance;
        Object obj2 = context;
        ((ProxyChannelHandler)instance).handshakeComplete = true;

        while (true) {
            Object obj3 = ((ProxyChannelHandler)obj).pendingWrites.poll();
            ProxyChannelHandler.Pending pending = (ProxyChannelHandler.Pending)obj3;
            if (pending == null) {
                ((ChannelHandlerContext)obj2).flush();
                Object responseBuffer = ((ProxyChannelHandler)obj).responseBuffer;
                ((ProxyChannelHandler)obj).responseBuffer = null;
                if (responseBuffer != null && ((ByteBuf)responseBuffer).isReadable()) {
                    ((ChannelHandlerContext)obj2).fireChannelRead(responseBuffer);
                } else if (responseBuffer != null) {
                    ((ByteBuf)responseBuffer).release();
                }

                ((ChannelHandlerContext)obj2).pipeline().remove((ChannelHandler)obj);
                return;
            }

            Object messageResult = ProxyChannelHandler.Pending.messageImpl(pending);
            Object promiseResult = ProxyChannelHandler.Pending.promiseImpl(pending);
            ((ChannelHandlerContext)obj2).write(messageResult, (ChannelPromise)promiseResult);
        }
    }

    static {
        AttributeKey proxyAttribute = AttributeKey.valueOf("veylance_proxy");
        PROXY_ATTRIBUTE = proxyAttribute;
        ThreadLocal threadLocal = new ThreadLocal();
        PROXY_OVERRIDE = threadLocal;
    }

    public record Pending(Object message, ChannelPromise promise) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(recordToString((ProxyChannelHandler.Pending)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return recordHashCode((ProxyChannelHandler.Pending)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public Object message() {
            return messageImpl(this);
        }

        public ChannelPromise promise() {
            return (ChannelPromise)promiseImpl(this);
        }

        private static String recordToString(ProxyChannelHandler.Pending pending) {
            return RecordSupport.toString(pending, ProxyChannelHandler.Pending.class, "message;promise", "1:message\n1:promise");
        }

        private static int recordHashCode(ProxyChannelHandler.Pending pending) {
            return RecordSupport.hashCode(pending, ProxyChannelHandler.Pending.class, "message;promise", "1:message\n1:promise");
        }

        private static boolean recordEquals(ProxyChannelHandler.Pending pending, Object other) {
            return RecordSupport.equals(pending, other, ProxyChannelHandler.Pending.class, "message;promise", "1:message\n1:promise");
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((ProxyChannelHandler.Pending)instance, other);
        }

        public static Object messageImpl(Object instance) {
            return ((ProxyChannelHandler.Pending)instance).message;
        }

        public static Object promiseImpl(Object instance) {
            return ((ProxyChannelHandler.Pending)instance).promise;
        }

    }
}
