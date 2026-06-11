package code;

import javax.swing.*;

public class BackChess {
    static boolean backFlag = false;        //是否可以悔棋
    static int[] lastChess = new int[4];      //记录上一步：【要移动的棋子的坐标X，Y，之前的坐标X，Y】

    //悔棋
    public static Boolean backChessJudge(int[][] chessMap) {
        if (backFlag) {
            chessMap[lastChess[2]][lastChess[3]] = chessMap[lastChess[0]][lastChess[1]];        //将移动前的位置重新放入棋子
            chessMap[lastChess[0]][lastChess[1]] = 5;       //将现在的位置置空
            backFlag = false;
            return true;        //代表已经悔棋了
        }else{
            LanguageManager lm = LanguageManager.getInstance();
            JOptionPane.showMessageDialog(null,
                    lm.getString("dialog.cannotUndo"),
                    lm.getString("dialog.errorTitle"),
                    JOptionPane.PLAIN_MESSAGE);
            return false;       //代表没有悔棋
        }
    }
}

