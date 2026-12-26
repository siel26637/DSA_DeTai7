package core.trie;

import java.util.HashMap;
import java.util.Map;

class RadixNode {
    String edgeLabel;                  
    Map<Character, RadixNode> children; 
    boolean isEnd;                     
    long frequency;                    

    RadixNode(String edgeLabel) {
        this.edgeLabel = edgeLabel;
    }

    RadixNode getChild(char c) {
        return children == null ? null : children.get(c);
    }

    void putChild(RadixNode child) {
        if (children == null) {
            children = new HashMap<>(2);
        }
        children.put(child.edgeLabel.charAt(0), child);
    }
}