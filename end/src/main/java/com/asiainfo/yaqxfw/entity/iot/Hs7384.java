package com.asiainfo.yaqxfw.entity.iot;

/**
 * @author Shi
 * @version 1.0
 * @description: TODO
 * @date 2024/8/22 10:58
 */

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

@TableName(value ="HS7384")
@Data
public class Hs7384 implements Serializable {
    /**
     * 数据时间
     */
    @TableId
    private Date TT;

    /**
     *
     */
    private Integer ID;

    /**
     *
     */
    private String SID;

    /**
     *
     */
    private Date ITT;

    /**
     *
     */
    private Double AA;

    /**
     *
     */
    private Double AB;

    /**
     *
     */
    private Double AC;

    /**
     *
     */
    private Double AD;

    /**
     * 风向
     */
    private Double AE;

    /**
     * 风速
     */
    private Double AF;

    /**
     *
     */
    private Double AEMX;

    /**
     *
     */
    private Double AFMX;

    /**
     *
     */
    private String AFMXT;

    /**
     *
     */
    private Double AAMX;

    /**
     *
     */
    private Double ABMX;

    /**
     *
     */
    private String ABMXT;

    /**
     *
     */
    private Double b1B;

    /**
     *
     */
    private String BB;

    /**
     * 过去1小时雨量
     */
    private Double BA;

    /**
     * 整点时间气温
     */
    private Double BC;

    /**
     *
     */
    private Double BCMX;

    /**
     *
     */
    private String BCMXT;

    /**
     *
     */
    private Double BCMN;

    /**
     *
     */
    private String BCMNT;

    /**
     *
     */
    private Double BD;

    /**
     *
     */
    private Double BDMN;

    /**
     *
     */
    private String BDMNT;

    /**
     *
     */
    private Double BP;

    /**
     *
     */
    private Double BPMX;

    /**
     *
     */
    private String BPMXT;

    /**
     *
     */
    private Double BPMN;

    /**
     *
     */
    private String BPMNT;

    /**
     *
     */
    private String BN;

    /**
     *
     */
    private Double HDMFL;

    /**
     *
     */
    private String AKB;

    /**
     *
     */
    private Double DA;

    /**
     *
     */
    private Double DAL;

    /**
     *
     */
    private Double DAMX;

    /**
     *
     */
    private String DAMXT;

    /**
     *
     */
    private Double DE;

    /**
     *
     */
    private Double DEL;

    /**
     *
     */
    private Double DEMX;

    /**
     *
     */
    private String DEMXT;

    /**
     *
     */
    private Double DEMN;

    /**
     *
     */
    private String DEMNT;

    /**
     *
     */
    private Double AHC;

    /**
     *
     */
    private Double AHD;

    /**
     *
     */
    private Double BX;

    /**
     *
     */
    private Double BXMX;

    /**
     *
     */
    private String BXMXT;

    /**
     *
     */
    private Double BXMN;

    /**
     *
     */
    private String BXMNT;

    /**
     *
     */
    private Double BE;

    /**
     *
     */
    private Double BEMX;

    /**
     *
     */
    private String BEMXT;

    /**
     *
     */
    private Double BEMN;

    /**
     *
     */
    private String BEMNT;

    /**
     *
     */
    private Double BF;

    /**
     *
     */
    private Double BG;

    /**
     *
     */
    private Double BH;

    /**
     *
     */
    private Double BI;

    /**
     *
     */
    private Double BJ;

    /**
     *
     */
    private Double BK;

    /**
     *
     */
    private Double BL;

    /**
     *
     */
    private Double BM;

    /**
     *
     */
    private String ZCW;

    /**
     *
     */
    private Double HB1T;

    /**
     *
     */
    private Double HB1TMN;

    /**
     *
     */
    private String HB1TMNT;

    /**
     *
     */
    private Double HB10T;

    /**
     *
     */
    private Double HB10TMN;

    /**
     *
     */
    private String HB10TMNT;

    /**
     *
     */
    private String HBCD;

    /**
     *
     */
    private String HB15CD;

    /**
     *
     */
    private String HB60CD;

    /**
     *
     */
    private Double HBV;

    /**
     *
     */
    private Double HBVMX;

    /**
     *
     */
    private String HBVMXT;

    /**
     *
     */
    private Double HBVMN;

    /**
     *
     */
    private String HBVMNT;

    /**
     *
     */
    private Double HBB1B;

    /**
     *
     */
    private Double HBBA;

    /**
     *
     */
    private String HBMV;

    /**
     *
     */
    private String HBHV;

    /**
     *
     */
    private String OE;

    /**
     *
     */
    private String OD;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
