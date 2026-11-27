package cn.adwadg.murasame.playerdata;

public class PlayerSoulData {
    private boolean showMurasameSoul = true;

    public boolean shouldShowMurasameSoul() {
        return showMurasameSoul;
    }

    public void setShowMurasameSoul(boolean show) {
        this.showMurasameSoul = show;
    }

    public void copyFrom(PlayerSoulData source) {
        this.showMurasameSoul = source.showMurasameSoul;
    }
}
