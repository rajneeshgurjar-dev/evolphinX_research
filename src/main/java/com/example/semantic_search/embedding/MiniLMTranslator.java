package com.example.semantic_search.embedding;

import ai.djl.huggingface.tokenizers.Encoding;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDList;
import ai.djl.ndarray.NDManager;
import ai.djl.translate.Batchifier;
import ai.djl.translate.Translator;
import ai.djl.translate.TranslatorContext;

public class MiniLMTranslator implements Translator<String, float[]> {

    private final ModelLoader modelLoader;

    public MiniLMTranslator(ModelLoader modelLoader) {
        this.modelLoader = modelLoader;
    }

    @Override
    public NDList processInput(TranslatorContext ctx, String input) {

        Encoding encoding = modelLoader.getTokenizer().encode(input);
        NDManager manager = ctx.getNDManager();

        long[] ids = encoding.getIds();
        long[] mask = encoding.getAttentionMask();

        int seqLen = ids.length;

        // 🔥 IMPORTANT: build 2D arrays directly (NO reshape)
        long[][] inputIds = new long[][]{ids};
        long[][] attentionMask = new long[][]{mask};
        long[][] tokenTypeIds = new long[][]{new long[seqLen]};

        NDArray inputIdsNd = manager.create(inputIds);
        NDArray attentionMaskNd = manager.create(attentionMask);
        NDArray tokenTypeIdsNd = manager.create(tokenTypeIds);

        return new NDList(inputIdsNd, attentionMaskNd, tokenTypeIdsNd);
    }

    @Override
    public float[] processOutput(TranslatorContext ctx, NDList list) {

        /*
         Output shape: [1, seqLen, 384]
         Flattened safely
        */
        NDArray embeddings = list.get(0);
        float[] flat = embeddings.toFloatArray();

        int hiddenSize = 384;
        int seqLen = flat.length / hiddenSize;

        float[] sentenceEmbedding = new float[hiddenSize];

        // ✅ Safe mean pooling
        for (int token = 0; token < seqLen; token++) {
            int offset = token * hiddenSize;
            for (int i = 0; i < hiddenSize; i++) {
                sentenceEmbedding[i] += flat[offset + i];
            }
        }

        for (int i = 0; i < hiddenSize; i++) {
            sentenceEmbedding[i] /= seqLen;
        }

        return sentenceEmbedding;
    }

    @Override
    public Batchifier getBatchifier() {
        return null;
    }
}
