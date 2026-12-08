package com.onebookingonline.obotravel;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Flow;

/**
 * Collects an answer body and fails as soon as it grows over the size cap.
 * For a redirect or a 401 the body is not read at all.
 */
final class CappedBody implements HttpResponse.BodySubscriber<byte[]> {

    /** Raised when an answer is over the size cap. */
    static final class TooLarge extends IOException {
        private static final long serialVersionUID = 1L;
        final transient int status;

        TooLarge(int status) {
            super("the answer is over the size cap");
            this.status = status;
        }
    }

    static HttpResponse.BodySubscriber<byte[]> handle(HttpResponse.ResponseInfo info, int maxBytes) {
        int status = info.statusCode();
        if ((status >= 300 && status < 400) || status == 401) {
            return HttpResponse.BodySubscribers.replacing(new byte[0]);
        }
        long declared = info.headers().firstValueAsLong("Content-Length").orElse(-1L);
        return new CappedBody(maxBytes, status, declared > maxBytes);
    }

    private final CompletableFuture<byte[]> result = new CompletableFuture<>();
    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private final int maxBytes;
    private final int status;
    private final boolean declaredTooLarge;
    private Flow.Subscription subscription;
    private long received;

    private CappedBody(int maxBytes, int status, boolean declaredTooLarge) {
        this.maxBytes = maxBytes;
        this.status = status;
        this.declaredTooLarge = declaredTooLarge;
    }

    @Override
    public CompletionStage<byte[]> getBody() {
        return result;
    }

    @Override
    public void onSubscribe(Flow.Subscription subscription) {
        this.subscription = subscription;
        if (declaredTooLarge) {
            subscription.cancel();
            result.completeExceptionally(new TooLarge(status));
        } else {
            subscription.request(Long.MAX_VALUE);
        }
    }

    @Override
    public void onNext(List<ByteBuffer> items) {
        if (result.isDone()) {
            return;
        }
        for (ByteBuffer chunk : items) {
            received += chunk.remaining();
            if (received > maxBytes) {
                subscription.cancel();
                result.completeExceptionally(new TooLarge(status));
                return;
            }
            byte[] bytes = new byte[chunk.remaining()];
            chunk.get(bytes);
            buffer.write(bytes, 0, bytes.length);
        }
    }

    @Override
    public void onError(Throwable throwable) {
        result.completeExceptionally(throwable);
    }

    @Override
    public void onComplete() {
        result.complete(buffer.toByteArray());
    }
}
