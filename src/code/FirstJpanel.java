package code;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UnsupportedEncodingException;

public class FirstJpanel extends Jpanel implements LanguageManager.LanguageChangeListener {
    /**图片路径*/
    String path = System.getProperty("user.dir") + File.separator + "src" + File.separator + "resource" + File.separator;

    Boolean tableflag = false;      //排行榜显示标志位
    static Boolean jpanelSwitch = false;      //面板切换标志位，true代表对战面板，false代表首页面板
    static Boolean musicSwitch = false;     //音乐切换标志位，是否切换为开始背景音乐，false代表不需要，true代表需要
    int tableDate[] = new int[3];       //存储排行榜数据
    String dateRow = null;        //读取排行榜每行数据

    MusicPlayer enterGameSound = null;      //创建进入游戏音乐变量
    MusicPlayer backgroundSound = null;     //创建对战背景音乐变量
    BufferedImage backGround;       //存放游戏背景
    BufferedImage gameRule;      //创建游戏规则变量
    BufferedImage title;        //创建标题变量
    BufferedImage table;        //创建排行榜变量
    Jpanel jpanel = null;       //创建面板变量

    Button startButton = new Button(100, 420, 182, 52, "startbutton.png", "startbuttondown.png");        //创建对弈按钮实例对象
    Button tableButton = new Button(100, 500, 182, 52, "tablebutton.png", "tablebuttondown.png");     //创建排行榜按钮实例对象
    Button backButton = new Button(100, 500, 182, 52, "backbutton.png", "backbuttondown.png");        //创建返回按钮实例对象

    JLabel languageLabel;
    JComboBox<String> languageComboBox;

    public FirstJpanel() {
        LanguageManager.getInstance().addLanguageChangeListener(this);

        //设置布局，并添加按钮
        setLayout(null);

        add(startButton);
        add(tableButton);
        backButton.setVisible(false);       //返回按钮隐藏
        add(backButton);

        initLanguageSelector();

        //创建背景音乐实例对象并播放
        try {
            enterGameSound = new MusicPlayer("entergamesound.wav", true);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }catch (UnsupportedEncodingException e){
            e.printStackTrace();
        }
        enterGameSound.play();

        //创建对战背景音乐实例对象
        try {
            backgroundSound = new MusicPlayer("backgroundsound.wav", true);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }catch (UnsupportedEncodingException e){
            e.printStackTrace();
        }

        //获取图片
        try {
            gameRule = ImageIO.read(new File(path + "image/gamerule.png"));       //获取游戏规则图片
            backGround = ImageIO.read(new File(path + "image/background.png"));       //获取游戏背景图片
            title = ImageIO.read(new File(path + "image/gamename.png"));       //获取标题图片
            table = ImageIO.read(new File(path + "image/table.png"));     //获取排行榜图片
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println(LanguageManager.getInstance().getString("error.imageNotFound"));
        }

        //按钮点击事件
        startButton.addActionListener(new ActionListener() {        //对弈按钮
            public void actionPerformed(ActionEvent e) {

                Sound.buttonDown();     //播放按钮按下音效

                LanguageManager lm = LanguageManager.getInstance();
                //选择模式对话框
                int select = JOptionPane.showConfirmDialog(null,
                        lm.getString("dialog.selectMode"),
                        lm.getString("dialog.selectModeTitle"),
                        JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
                switch (select) {

                    //是按钮（人机模式）
                    case 0: {
                        JOptionPane.showMessageDialog(null,
                                lm.getString("dialog.computerPlayerInfo"),
                                lm.getString("dialog.infoTitle"),
                                JOptionPane.INFORMATION_MESSAGE);
                        Jpanel.computer = true;     //切换为人机模式
                        switchJpanel();     //面板切换
                        break;
                    }

                    //否按钮（双人模式）
                    case 1: {
                        Jpanel.computer = false;     //切换为双人模式
                        switchJpanel();     //面板切换
                        jpanel.button();
                        break;
                    }
                }


            }
        });

        tableButton.addActionListener(new ActionListener() {        //排行榜按钮
            @Override
            public void actionPerformed(ActionEvent e) {
                Sound.buttonDown();     //播放按钮按下音效

                Table.readDate();       //读取排行榜文件
                tableDate = Table.getDate();      //获取最新排行榜数据

                tableflag = true;       //排行榜显示
                tableButton.setVisible(false);        //隐藏排行榜按钮
                backButton.setVisible(true);        // 显示返回按钮
                repaint();
            }
        });

        backButton.addActionListener(new ActionListener() {     //返回按钮
            @Override
            public void actionPerformed(ActionEvent e) {
                Sound.buttonDown();     //播放按钮按下音效
                tableflag = false;      //排行榜隐藏
                backButton.setVisible(false);     //隐藏返回按钮
                tableButton.setVisible(true);       //显示排行榜按钮
                repaint();      //重绘
            }
        });
    }

    private void initLanguageSelector() {
        LanguageManager lm = LanguageManager.getInstance();

        languageLabel = new JLabel(lm.getString("ui.language") + ":");
        languageLabel.setBounds(780, 20, 80, 30);
        languageLabel.setForeground(Color.WHITE);
        languageLabel.setFont(lm.getFont(Font.BOLD, 16));
        add(languageLabel);

        String[] languages = {
                lm.getString("ui.languageZh"),
                lm.getString("ui.languageEn"),
                lm.getString("ui.languageJa")
        };
        languageComboBox = new JComboBox<>(languages);
        languageComboBox.setBounds(780, 55, 120, 30);
        languageComboBox.setFont(lm.getFont(Font.PLAIN, 14));

        String currentLang = lm.getLanguage();
        switch (currentLang) {
            case LanguageManager.LANG_EN_US:
                languageComboBox.setSelectedIndex(1);
                break;
            case LanguageManager.LANG_JA_JP:
                languageComboBox.setSelectedIndex(2);
                break;
            case LanguageManager.LANG_ZH_CN:
            default:
                languageComboBox.setSelectedIndex(0);
                break;
        }

        languageComboBox.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = languageComboBox.getSelectedIndex();
                    switch (index) {
                        case 0:
                            lm.setLanguage(LanguageManager.LANG_ZH_CN);
                            break;
                        case 1:
                            lm.setLanguage(LanguageManager.LANG_EN_US);
                            break;
                        case 2:
                            lm.setLanguage(LanguageManager.LANG_JA_JP);
                            break;
                    }
                }
            }
        });

        add(languageComboBox);
    }

    private void updateLanguageUI() {
        LanguageManager lm = LanguageManager.getInstance();
        languageLabel.setText(lm.getString("ui.language") + ":");
        languageLabel.setFont(lm.getFont(Font.BOLD, 16));
        languageComboBox.setFont(lm.getFont(Font.PLAIN, 14));

        languageComboBox.removeAllItems();
        languageComboBox.addItem(lm.getString("ui.languageZh"));
        languageComboBox.addItem(lm.getString("ui.languageEn"));
        languageComboBox.addItem(lm.getString("ui.languageJa"));

        String currentLang = lm.getLanguage();
        switch (currentLang) {
            case LanguageManager.LANG_EN_US:
                languageComboBox.setSelectedIndex(1);
                break;
            case LanguageManager.LANG_JA_JP:
                languageComboBox.setSelectedIndex(2);
                break;
            case LanguageManager.LANG_ZH_CN:
            default:
                languageComboBox.setSelectedIndex(0);
                break;
        }
    }

    //面板切换
    public void switchJpanel() {
        Chess.step = 0;     //重置步数

        //声音切换
        enterGameSound.stop();      //停止播放进入游戏声音
        backgroundSound.play();     //播放对战背景音乐

        //隐藏按钮
        remove(tableButton);
        remove(backButton);
        remove(startButton);

        //面板切换
        jpanel = new Jpanel();      //创建面板实例对象
        jpanel.setVisible(true);
        jpanelSwitch = true;
        add(jpanel);
        jpanel.repaint();
    }

    //绘制
    public void paint(Graphics g) {

        //当显示首页面板时，才绘制
        if (!jpanelSwitch) {

            //绘制背景(图片，x坐标，y坐标，全部填充）
            g.drawImage(backGround, 0, 0, null);       //绘制背景
            g.drawImage(title, 150, 70, 70, 280, null);        //绘制标题

            if (tableflag) {
                g.drawImage(table, 370, 0, 587, 725, null);      //绘制排行榜
            } else {
                g.drawImage(gameRule, 370, 0, 587, 725, null);        //绘制游戏规则
            }

            //绘制排行榜数据
            if (backButton.isVisible()) {
                Font f = LanguageManager.getInstance().getFont(Font.BOLD + Font.ITALIC, 40);
                g.setColor(Color.RED);
                g.setFont(f);
                for (int x = 2; x >= 0; x--) {
                    dateRow = LanguageManager.getInstance().getString("game.rank", (3 - x), tableDate[x]);
                    g.drawString(dateRow, 550, 250 + (100 * (2 - x)));
                }
            }

            //按钮
            add(startButton);
            add(tableButton);
            add(backButton);
            add(languageLabel);
            add(languageComboBox);
            startButton.requestFocus();
            tableButton.requestFocus();
            backButton.requestFocus();
        }

        //音乐切换
        if (musicSwitch) {
            backgroundSound.stop();
            enterGameSound.play();
            musicSwitch = false;
        }
    }

    @Override
    public void onLanguageChanged(String newLanguage) {
        updateLanguageUI();
        repaint();
    }
}
