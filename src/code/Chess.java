package code;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;

public class Chess {

    /**下棋标志位*/
    Random r = new Random();      //创建随机数r，以时间戳为种子
    Boolean downChesser = r.nextBoolean();     //随机生成下棋标志位，true代表黑棋方，false代表白棋方

    //输赢判断依据
    int whiteEat = 0;       //白方吃子数量
    int blackEat = 0;       //黑方吃子数量

    /**下棋步数记录*/
    static int step = 0;

    /**图片路径*/
    String path = System.getProperty("user.dir") + File.separator + "src" + File.separator + "resource" + File.separator;

    /**创建图片*/
    /**创建黑棋子变量*/
    BufferedImage piece0 = null;
    /**创建黑棋子选中变量*/
    BufferedImage piece01 = null;
    /**创建白棋子变量*/
    BufferedImage piece1 = null;
    /**创建白棋子选中变量*/
    BufferedImage piece11 = null;
    /**创建白棋下棋方变量*/
    BufferedImage whiteer = null;
    /**创建黑棋下棋方变量*/
    BufferedImage blacker = null;
    /**创建获胜方标题变量*/
    BufferedImage winerTitle = null;
    /**创建下棋方标题变量*/
    BufferedImage downChesserTitle = null;

    /**存放现在点击的位置：行，列，checkMap[行][列]*/
    int[] nowClick = {-1, -1, -1};
    /**存放之前点击的位置*/
    int[] beforeClick = {-1, -1, -1};
    /**存放选中的棋子坐标*/
    int[] selected = {-1, -1};

    /**获取棋子以及下棋方标题图片*/
    public Chess() {
        try {
            System.out.println(LanguageManager.getInstance().getString("debug.path", path));
            //获取黑棋子图片
            piece0 = ImageIO.read(new File(path + "image/piece0.png"));
            //获取黑棋子选中图片
            piece01 = ImageIO.read(new File(path + "image/piece01.png"));
            //获取白棋子图片
            piece1 = ImageIO.read(new File(path + "image/piece1.png"));
            //获取白棋子选中图片
            piece11 = ImageIO.read(new File(path + "image/piece11.png"));
            //获取白棋下棋方图片
            whiteer = ImageIO.read(new File(path + "image/whiteer.png"));
            //获取黑棋下棋方图片
            blacker = ImageIO.read(new File(path + "image/blacker.png"));
            //获取下棋方标题图片
            winerTitle = ImageIO.read(new File(path + "image/winertitle.png"));
            //获取下棋方标题图片
            downChesserTitle = ImageIO.read(new File(path + "image/downchessertitle.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //棋子选中状态
    public void selectChess(int[][] chessMap, int clickrow, int clickcol) {

        //根据点击棋子判断需要改变的选中图片
        if (chessMap[clickrow][clickcol] == 1) {
            chessSelected(chessMap, clickrow, clickcol);      //监测保证只有一个棋子为选中状态
            chessMap[clickrow][clickcol] = 3;        //黑棋方选中

        }
        if (chessMap[clickrow][clickcol] == 2) {
            chessSelected(chessMap, clickrow, clickcol);      //监测保证只有一个棋子为选中状态
            chessMap[clickrow][clickcol] = 4;        //白棋方选中
        }
    }

    // 选中状态检测
    public void chessSelected(int[][] chessMap, int clickrow, int clickcol) {

        // 更新选中棋子坐标，并取消上个棋子的选中
        if (selected[0] != -1) {
            if (chessMap[selected[0]][selected[1]] != 5) {        //如果上次选中状态的棋子位置为空了，则不需要更改选中状态
                chessMap[selected[0]][selected[1]] -= 2;
            }
        }
        selected[0] = clickrow;
        selected[1] = clickcol;
    }

    //清空选中状态
    public void removeSelected(int[][] chessMap){
        if(chessMap[selected[0]][selected[1]] == 4 || chessMap[selected[0]][selected[1]] == 3) chessMap[selected[0]][selected[1]] -= 2;        //清空选中
        selected[0] = selected[1] = -1;     //代表此时没有选中的棋子

    }

    //更新上一次点击位置
    public void reBeforeClick() {
        beforeClick[0] = nowClick[0];
        beforeClick[1] = nowClick[1];
        beforeClick[2] = nowClick[2];
    }

    //更新本次点击位置
    public void reNowClick(int clickrow, int clickcol, int[][] chessMap) {
        nowClick[0] = clickrow;
        nowClick[1] = clickcol;
        nowClick[2] = chessMap[clickrow][clickcol];
    }


    //棋子移动
    public void chessMove(int[][] chessMap) {
        if (nowClick[2] == 5 && (beforeClick[2] == 3 || beforeClick[2] == 4)) {     //如果上次选中了棋子，这次选中了空位
            if ((nowClick[0] == beforeClick[0] && Math.abs(nowClick[1] - beforeClick[1]) == 1) || (nowClick[1] == beforeClick[1] && Math.abs(nowClick[0] - beforeClick[0]) == 1)) {
                chessMap[beforeClick[0]][beforeClick[1]] = 5;       //将上次选中的棋子置空
                chessMap[nowClick[0]][nowClick[1]] = beforeClick[2] - 2;       //将本次选中的空位用之前选中的棋子代替，-2是使棋子恢复未选中状态
                Sound.chessDown();      //下棋音效
                step++;     //下棋步数加一

                //悔棋相关操作
                BackChess.lastChess[0] = nowClick[0];           //需要悔棋的棋子坐标
                BackChess.lastChess[1] = nowClick[1];
                BackChess.lastChess[2] = beforeClick[0];        //要悔棋棋子的原坐标
                BackChess.lastChess[3] = beforeClick[1];
                BackChess.backFlag = true;      //可以悔棋

                //吃子判断
                eatChess(chessMap);

                downChesser = !downChesser;       //更改下棋方

            } else {
                chessMap[beforeClick[0]][beforeClick[1]] = beforeClick[2] - 2;      //取消选中
                selected[0] = selected[1] = -1;     //置空选中棋子坐标
            }
        }
    }

    //吃子判断
    public void eatChess(int[][] chessMap) {
        int sum;

        //对当前点击所在行和列进行判断

        //行 0111 情况
        if (chessMap[nowClick[0]][0] == 5) {

            sum = 0;

            //获取剩余三个棋子的和
            for (int x = 1; x < 4; x++) {
                sum += chessMap[nowClick[0]][x];
            }

            //点击黑棋，三个棋子为112/211/121，中间为1
            if (downChesser && sum == 4 && chessMap[nowClick[0]][2] == 1) {
                if (chessMap[nowClick[0]][1] == 2) {
                    chessMap[nowClick[0]][1] = 5;        //黑棋吃子
                } else {
                    chessMap[nowClick[0]][3] = 5;
                }
                Sound.eat();        //吃子音效
                BackChess.backFlag = false;     //如果已经吃子，则不能悔棋
                blackEat += 1;      //黑棋吃子数加一
                return;
                //点击白棋，三个棋子为221/122/212，中间为2
            } else if (!downChesser && sum == 5 && chessMap[nowClick[0]][2] == 2) {
                if (chessMap[nowClick[0]][1] == 1) {
                    chessMap[nowClick[0]][1] = 5;       //白棋吃子
                } else {
                    chessMap[nowClick[0]][3] = 5;
                }
                Sound.eat();        //吃子音效
                BackChess.backFlag = false;     //如果已经吃子，则不能悔棋
                whiteEat += 1;      //白棋吃子数加一
                return;
            }
        }

        //行 1110 情况
        if (chessMap[nowClick[0]][3] == 5) {

            sum = 0;

            //获取剩余三个棋子的和
            for (int x = 0; x < 3; x++) {
                sum += chessMap[nowClick[0]][x];
            }

            //点击黑棋，三个棋子为112/211/121，中间为1
            if (downChesser && sum == 4 && chessMap[nowClick[0]][1] == 1) {
                if (chessMap[nowClick[0]][0] == 2) {
                    chessMap[nowClick[0]][0] = 5;        //黑棋吃子
                } else {
                    chessMap[nowClick[0]][2] = 5;
                }
                Sound.eat();        //吃子音效
                BackChess.backFlag = false;     //如果已经吃子，则不能悔棋
                blackEat += 1;      //黑棋吃子数加一
                return;

                //点击白棋，三个棋子为221/122/212，中间为2
            } else if (!downChesser && sum == 5 && chessMap[nowClick[0]][1] == 2) {
                if (chessMap[nowClick[0]][0] == 1) {
                    chessMap[nowClick[0]][0] = 5;       //白棋吃子
                } else {
                    chessMap[nowClick[0]][2] = 5;
                }
                Sound.eat();        //吃子音效
                BackChess.backFlag = false;     //如果已经吃子，则不能悔棋
                whiteEat += 1;      //白棋吃子数加一
                return;
            }
        }

        //列 0111 情况
        if (chessMap[0][nowClick[1]] == 5) {

            sum = 0;

            //获取剩余三个棋子的和
            for (int x = 1; x < 4; x++) {
                sum += chessMap[x][nowClick[1]];
            }

            //点击黑棋，三个棋子为112/211/121，中间为1
            if (downChesser && sum == 4 && chessMap[2][nowClick[1]] == 1) {
                if (chessMap[3][nowClick[1]] == 2) {
                    chessMap[3][nowClick[1]] = 5;        //黑棋吃子
                } else {
                    chessMap[1][nowClick[1]] = 5;
                }
                Sound.eat();        //吃子音效
                BackChess.backFlag = false;     //如果已经吃子，则不能悔棋
                blackEat += 1;      //黑棋吃子数加一
                return;

                //点击白棋，三个棋子为221/122/212，中间为2
            } else if (!downChesser && sum == 5 && chessMap[2][nowClick[1]] == 2) {
                if (chessMap[3][nowClick[1]] == 1) {
                    chessMap[3][nowClick[1]] = 5;       //白棋吃子
                } else {
                    chessMap[1][nowClick[1]] = 5;
                }
                Sound.eat();        //吃子音效
                BackChess.backFlag = false;     //如果已经吃子，则不能悔棋
                whiteEat += 1;      //白棋吃子数加一
                return;
            }
        }

        //列 1110 情况
        if (chessMap[3][nowClick[1]] == 5) {

            sum = 0;

            //获取剩余三个棋子的和
            for (int x = 0; x < 3; x++) {
                sum += chessMap[x][nowClick[1]];
            }

            //点击黑棋，三个棋子为112/211/121，中间为1
            if (downChesser && sum == 4 && chessMap[1][nowClick[1]] == 1) {
                if (chessMap[2][nowClick[1]] == 2) {
                    chessMap[2][nowClick[1]] = 5;        //黑棋吃子
                } else {
                    chessMap[0][nowClick[1]] = 5;
                }
                Sound.eat();        //吃子音效
                BackChess.backFlag = false;     //如果已经吃子，则不能悔棋
                blackEat += 1;      //黑棋吃子数加一
                return;

                //点击白棋，三个棋子为221/122/212，中间为2
            } else if (!downChesser && sum == 5 && chessMap[1][nowClick[1]] == 2) {
                if (chessMap[2][nowClick[1]] == 1) {
                    chessMap[2][nowClick[1]] = 5;       //白棋吃子
                } else {
                    chessMap[0][nowClick[1]] = 5;
                }
                Sound.eat();        //吃子音效
                BackChess.backFlag = false;     //如果已经吃子，则不能悔棋
                whiteEat += 1;      //白棋吃子数加一
                return;
            }
        }
    }

    //输赢判断
    public int winLose() {
        if (whiteEat == 3){
            return 2;      //白棋获胜
        }
        if(blackEat == 3) {
            return 1;       //黑棋获胜
        }
        return 3;       //没有获胜方
    }
}
