package com.automation.script.generator;

import java.util.LinkedHashSet;
import java.util.Set;

public class UniqueTextMerger {

    private final Set<String> uniqueBlocks = new LinkedHashSet<>();

    /**
     * Add a new block of generated text. If duplicate, ignored.
     * @param block Generated text block
     */
    public void addBlock(String block) {
        uniqueBlocks.add(block.trim());
    }

    /**
     * Returns all unique blocks concatenated with two line breaks.
     * @return Merged string
     */
    public String getMergedText() {
        StringBuilder sb = new StringBuilder();
        for (String block : uniqueBlocks) {
            sb.append(block).append("\n\n");
        }
        return sb.toString().trim();
    }
}

