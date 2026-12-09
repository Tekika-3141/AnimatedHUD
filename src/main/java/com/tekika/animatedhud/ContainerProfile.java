package com.tekika.animatedhud;

/** コンテナ背景1セット分の設定。複数作って、コンテナの種類ごとに割り当てる。 */
public final class ContainerProfile {
    public String image = "";              // 空 = 画像なし(バニラ表示)
    public String fit = "COVER";           // COVER / CONTAIN / STRETCH
    public int scalePercent = 100;         // 10..400
    public int alphaPercent = 85;          // 0..100
    public int offsetX = 0;                // -300..300 (GUI px)
    public int offsetY = 0;
    public int gifSpeedPercent = 100;      // 10..500
    public boolean drawSlotFrames = true;
    public int slotFrameAlphaPercent = 45;
    public int playerAreaAlphaPercent = 30; // インベントリのプレイヤー表示枠の部分だけの不透明度(0=画像を敷かない)

    public ContainerProfile copy() {
        ContainerProfile p = new ContainerProfile();
        p.image = image; p.fit = fit; p.scalePercent = scalePercent; p.alphaPercent = alphaPercent;
        p.offsetX = offsetX; p.offsetY = offsetY; p.gifSpeedPercent = gifSpeedPercent;
        p.drawSlotFrames = drawSlotFrames; p.slotFrameAlphaPercent = slotFrameAlphaPercent;
        p.playerAreaAlphaPercent = playerAreaAlphaPercent;
        return p;
    }

    public void clamp() {
        scalePercent = Math.max(10, Math.min(400, scalePercent));
        alphaPercent = Math.max(0, Math.min(100, alphaPercent));
        offsetX = Math.max(-300, Math.min(300, offsetX));
        offsetY = Math.max(-300, Math.min(300, offsetY));
        gifSpeedPercent = Math.max(10, Math.min(500, gifSpeedPercent));
        slotFrameAlphaPercent = Math.max(0, Math.min(100, slotFrameAlphaPercent));
        playerAreaAlphaPercent = Math.max(0, Math.min(100, playerAreaAlphaPercent));
        if (!"COVER".equals(fit) && !"CONTAIN".equals(fit) && !"STRETCH".equals(fit)) fit = "COVER";
        if (image == null) image = "";
    }
}
