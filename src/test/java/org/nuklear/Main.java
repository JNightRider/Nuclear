package org.nuklear;

public class Main {
    
    public static void main(String[] args) {
        NkLayout layout = NkLayout.builder()
                .BUFFER_INITIAL_SIZE(1024 * 4);
        
        System.out.println(layout.BUFFER_INITIAL_SIZE());
    }
}
