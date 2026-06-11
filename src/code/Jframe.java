package code;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Jframe extends JFrame implements LanguageManager.LanguageChangeListener {
    /**图片路径*/
    String path = System.getProperty("user.dir") + File.separator + "src" + File.separator + "resource" + File.separator;

    /**获取屏幕宽度*/
    int width = Toolkit.getDefaultToolkit().getScreenSize().width;
    /**获取屏幕高度*/
    int height = Toolkit.getDefaultToolkit().getScreenSize().height;

    BufferedImage icon = null;      //创建图标变量
    FirstJpanel firstJpanel = new FirstJpanel();        //创建首页面板实例对象

    public Jframe() {
        LanguageManager.getInstance().addLanguageChangeListener(this);

        //设置窗体属性
        updateTitle();      //设置窗体标题
        setBounds((width - 965) / 2, (height - 755) / 2, 965, 755);      //设置窗体显示位置以及大小，保证显示在屏幕中心
        setResizable(false);        //设置窗体不可更改大小
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);       //设置窗体关闭按钮会关闭程序


        //设置图标
        try {
            icon = ImageIO.read(new File(path + "image/icon.png"));
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println(LanguageManager.getInstance().getString("error.imageNotFound"));
        }

        setIconImage(icon);     //设置图标
        add(firstJpanel);       //向窗体中加入首页面板
    }

    private void updateTitle() {
        setTitle(LanguageManager.getInstance().getString("app.title"));
    }

    @Override
    public void onLanguageChanged(String newLanguage) {
        updateTitle();
        repaint();
    }
}
