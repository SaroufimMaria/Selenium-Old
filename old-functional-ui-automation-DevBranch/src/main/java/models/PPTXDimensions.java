package models;

public class PPTXDimensions {

    String x;
    String y;
    String width;
    String height;

    public PPTXDimensions(String x, String y, String width, String height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public PPTXDimensions() { }


    public String getX() {
        return x;
    }

    public void setX(String x) {
        this.x = x;
    }

    public String getY() {
        return y;
    }

    public void setY(String y) {
        this.y = y;
    }

    public String getWidth() {
        return width;
    }

    public void setWidth(String width) {
        this.width = width;
    }

    public String getHeight() {
        return height;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public PPTXDimensions getPPTXDimensions(String x, String y, String width, String height){
        return new PPTXDimensions(x, y, width, height);
    }

    @Override
    public String toString() {
        return "PPTXDimensions{" +
                "x='" + x + '\'' +
                ", y='" + y + '\'' +
                ", width='" + width + '\'' +
                ", height='" + height + '\'' +
                '}';
    }
}
