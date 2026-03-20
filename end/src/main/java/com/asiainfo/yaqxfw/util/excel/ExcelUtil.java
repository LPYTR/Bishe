package com.asiainfo.yaqxfw.util.excel;


import com.asiainfo.yaqxfw.entity.Telephone;
import com.asiainfo.yaqxfw.util.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @author LinPeng
 * @Date 2022/8/16
 * @description Excel表格的处理
 */
public class ExcelUtil {
    //总行数
    private static int totalRows = 0;
    //总条数
    private static int totalCells = 0;
    //错误信息接收器
    private static String errorMsg;

    // 数据库tel字段
    private static final int TEL_COLUMN = 0;
    // name字段
    private static final int NAME_COLUMN = 1;
    // province字段
    private static final int PROVINCE_COLUMN = 2;
    // city字段
    private static final int CITY_COLUMN = 3;
    // county字段
    private static final int COUNTY_COLUMN = 4;
    // town字段
    private static final int TOWN_COLUMN = 5;
    // village字段
    private static final int VILLAGE_COLUMN = 6;
    // street字段
    private static final int STREET_COLUMN = 7;
    // unit字段
    private static final int UNIT_COLUMN = 8;
    // slevel字段
    private static final int SLEVEL_COLUMN = 9;
    // type字段
    private static final int TYPE_COLUMN = 10;
    // sgroup字段
    private static final int SGROUP_COLUMN = 11;
    // last_service_time字段
    private static final int LAST_SERVICE_TIME_COLUMN = 12;
    // service_count字段
    private static final int SERVICE_COUNT_COLUMN = 13;
    // featrue_label字段
    private static final int FEATRUE_LABEL_COLUMN = 14;
    // frequency字段

    private static final int PRODUCT_CONFIRM_COLUMN = 15;
    private static final int RAINFORCAST_CONFIRM_COLUMN = 16;
    // product字段
    private static final int PRODUCT_COLUMN = 17;
    // edit_time字段
    private static final int EDIT_TIME_COLUMN = 18;
    // product_confirm字段
    // duty字段
    private static final int DUTY_COLUMN = 19;
    private static final int IS_OLD_PHONE_COLUMN = 20;

    // excel表格的版本：2007的excel文件后缀名是.xlsx
    private static final String EXCEL_2007 = "2007";
    // excel表格的版本：2007的excel文件后缀名是.xls
    private static final String EXCEL_2003 = "2003";
    // telephone表的字段数
    private static final int TELEPHONE_COLUNM_COUNT = 21;

    /**
     * 读EXCEL文件，获取信息集合
     *
     * @return
     */
    public static List<Telephone> getExcelInfo(String filePath) throws FileNotFoundException {
        File excelFile = new File(filePath);
        InputStream inputStream = (InputStream) new FileInputStream(excelFile);
        String fileName = excelFile.getName();
        try {
            if (!validateExcel(fileName)) {// 验证文件名是否合格
                return null;
            }
            boolean isExcel2003 = true;// 根据文件名判断文件是2003版本还是2007版本
            if (isExcel2007(fileName)) {
                isExcel2003 = false;
            }
            List<Telephone> userList = createExcel(inputStream, isExcel2003);
            return userList;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 根据excel里面的内容读取客户信息
     *
     * @param is          输入流
     * @param isExcel2003 excel是2003还是2007版本
     * @return
     * @throws IOException
     */
    public static List<Telephone> createExcel(InputStream is, boolean isExcel2003) {
        try {
            Workbook wb = null;
            if (isExcel2003) {// 当excel是2003时,创建excel2003
                wb = new HSSFWorkbook(is);
            } else {// 当excel是2007时,创建excel2007
                wb = new XSSFWorkbook(is);
            }
            List<Telephone> userList = readExcelValue(wb);// 读取Excel里面客户的信息
            return userList;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 读取excel表中的数据
     *
     * @param wb
     * @return
     */
    private static List<Telephone> readExcelValue(Workbook wb) {
        //默认会跳过第一行标题
        // 得到第一个shell
        Sheet sheet = wb.getSheetAt(0);
        // 得到Excel的行数
        totalRows = sheet.getPhysicalNumberOfRows();
        // 得到Excel的列数(前提是有行数)
        if (totalRows > 1 && sheet.getRow(0) != null) {
            totalCells = sheet.getRow(0).getPhysicalNumberOfCells();

        }
        List<Telephone> userList = new ArrayList<Telephone>();
        // 循环Excel行数
        for (int r = 0; r < totalRows; r++) {
            Row row = sheet.getRow(r);
            if (row == null) {
                continue;
            }
            Telephone user = new Telephone();
            // 循环Excel的列
            for (int c = 0; c <= totalCells; c++) {
                Cell cell = row.getCell(c);
                if (null != cell) {
                    // 第一列
                    if (c == TEL_COLUMN) {
                        //如果是纯数字,将单元格类型转为String
                        numberToString(cell);
                        user.setTel(cell.getStringCellValue());
                    }
                    // 第二列
                    if (c == NAME_COLUMN) {
                        numberToString(cell);
                        user.setName(cell.getStringCellValue());
                    }
                    // 第三列
                    if (c == PROVINCE_COLUMN) {
                        numberToString(cell);
                        user.setProvince(cell.getStringCellValue());
                    }

                    // 第四列
                    if (c == CITY_COLUMN) {
                        numberToString(cell);
//                        user.setElseInfo(String.valueOf(cell.getStringCellValue()));
                        user.setCity(cell.getStringCellValue());
                    }
                    // 第五列
                    if (c == COUNTY_COLUMN) {
                        numberToString(cell);
                        user.setCounty(cell.getStringCellValue());
                    }
                    // 第六列
                    if (c == TOWN_COLUMN) {
                        //如果是纯数字,将单元格类型转为String
                        numberToString(cell);
                        user.setTown(cell.getStringCellValue());
                    }
                    // 第七列
                    if (c == VILLAGE_COLUMN) {
                        numberToString(cell);
                        user.setVillage(cell.getStringCellValue());
                    }
                    // 第八列
                    if (c == STREET_COLUMN) {
                        numberToString(cell);
                        user.setStreet(cell.getStringCellValue());
                    }

                    // 第九列
                    if (c == UNIT_COLUMN) {
                        numberToString(cell);
//                        user.setElseInfo(String.valueOf(cell.getStringCellValue()));
                        user.setUnit(cell.getStringCellValue());
                    }
                    // 第十列
                    if (c == SLEVEL_COLUMN) {
                        numberToString(cell);
                        user.setSlevel(Integer.parseInt(cell.getStringCellValue()));
                    }
                    // 第十一列
                    if (c == TYPE_COLUMN) {
                        //如果是纯数字,将单元格类型转为String
                        numberToString(cell);
                        user.setType(cell.getStringCellValue());
                    }
                    // 第十二列
                    if (c == SGROUP_COLUMN) {
                        numberToString(cell);
                        user.setSgroup(cell.getStringCellValue());
                    }
                    // 第十三列
                    if (c == LAST_SERVICE_TIME_COLUMN) {
                        stringToNumber(cell);
//                        user.setLastServiceTime(cell.getLocalDateTimeCellValue());
                    }

                    // 第十四列
                    if (c == SERVICE_COUNT_COLUMN) {
                        numberToString(cell);
                        user.setServiceCount(Integer.parseInt(cell.getStringCellValue()));
                    }
                    // 第十五列
                    if (c == FEATRUE_LABEL_COLUMN) {
                        numberToString(cell);
                        user.setFeatrueLabel(cell.getStringCellValue());
                    }
                    // 第十六列
                    if (c == PRODUCT_CONFIRM_COLUMN) {
                        // 装换成boolean
                        if (cell.getCellTypeEnum() != CellType.BOOLEAN) {
                            cell.setCellType(CellType.BOOLEAN);
                        }
                        user.setProductConfirm(cell.getBooleanCellValue());
                    }
                    // 第十七列
                    if (c == RAINFORCAST_CONFIRM_COLUMN) {
                        // 装换成boolean
                        if (cell.getCellTypeEnum() != CellType.BOOLEAN) {
                            cell.setCellType(CellType.BOOLEAN);
                        }
                        user.setRainforcastConfirm(cell.getBooleanCellValue());
                    }
                    // 第十八列
                    if (c == PRODUCT_COLUMN) {
                        numberToString(cell);
                        user.setProduct(cell.getStringCellValue());
                    }
                    // 第十九列
                    if (c == EDIT_TIME_COLUMN) {
                        stringToNumber(cell);
                        //user.setEditTime(cell.getLocalDateTimeCellValue());
                    }

                    // 第20列
                    if (c == DUTY_COLUMN) {
                        numberToString(cell);
                        user.setDuty(cell.getStringCellValue());
                    }


                    // 第21列
                    if (c == IS_OLD_PHONE_COLUMN) {
                        // 装换成boolean
                        if (cell.getCellTypeEnum() != CellType.BOOLEAN) {
                            cell.setCellType(CellType.BOOLEAN);
                        }
                        user.setIsoldphone(cell.getBooleanCellValue());
                    }

                }
            }
            // 添加到list
            userList.add(user);
        }
        return userList;
    }

    /**
     * 验证EXCEL文件
     *
     * @param filePath
     * @return
     */
    public static boolean validateExcel(String filePath) {
        if (filePath == null || !(isExcel2003(filePath) || isExcel2007(filePath))) {
            errorMsg = "文件名不是excel格式";
            return false;
        }
        return true;
    }

    // @描述：是否是2003的excel，返回true是2003
    public static boolean isExcel2003(String filePath) {
        return filePath.matches("^.+\\.(?i)(xls)$");
    }

    //@描述：是否是2007的excel，返回true是2007
    public static boolean isExcel2007(String filePath) {
        return filePath.matches("^.+\\.(?i)(xlsx)$");
    }

    /**
     * 批量导出用户数据到Excel表
     *
     * @param outputFilePath
     * @param telephoneList
     * @param excelVersion
     * @throws IOException
     */
    public static void exportInfo(String outputFilePath, List<Telephone> telephoneList, String excelVersion) throws IOException {
        // 指定excel默认版本
        String version = EXCEL_2007;
        // 如果指定了版本就使用指定的版本
        if (StringUtils.isNotEmpty(excelVersion)) {
            version = excelVersion;
        }
        // 检查参数，如果为空则直接退出
        if (telephoneList == null) {
            return;
        }
        Workbook workBook = null;
        if (version.equals(EXCEL_2003)) {// 当excel是2003时,创建excel2003
            workBook = new HSSFWorkbook();
        }


        if (version.equals(EXCEL_2007)) {// 当excel是2007时,创建excel2007
            workBook = new XSSFWorkbook();
        }
        // 创建excel表单,名字为：Telephone
        Sheet telephone = workBook.createSheet("Telephone");
        // 数据的写入
        for (int r = 0; r < telephoneList.size(); r++) {
            // 创建第r行
            Row row = telephone.createRow(r);
            // 获取第r行的数据对象
            Telephone telephoneTemp = telephoneList.get(r);
            // TELEPHONE_COLUNM_COUNT是表中的字段总数
            for (int c = 0; c < TELEPHONE_COLUNM_COUNT; c++) {
                // 对应位置写入数据
                switch (c) {
                    case TEL_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getTel());
                        break;
                    case NAME_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getName());
                        break;
                    case PROVINCE_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getProvince());
                        break;
                    case CITY_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getCity());
                        break;
                    case COUNTY_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getCounty());
                        break;
                    case TOWN_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getTown());
                        break;
                    case VILLAGE_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getVillage());
                        break;
                    case STREET_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getStreet());
                        break;
                    case UNIT_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getUnit());
                        break;
                    case SLEVEL_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getSlevel());
                        break;
                    case TYPE_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getType());
                        break;
                    case SGROUP_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getSgroup());
                        break;
                    case LAST_SERVICE_TIME_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getLastServiceTime());
                        break;
                    case SERVICE_COUNT_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getServiceCount());
                        break;
                    case FEATRUE_LABEL_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getFeatrueLabel());
                        break;
                    case PRODUCT_CONFIRM_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getProductConfirm());
                        break;
                    case RAINFORCAST_CONFIRM_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getRainforcastConfirm());
                        break;
                    case PRODUCT_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getProduct());
                        break;
                    case EDIT_TIME_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getEditTime());
                        break;
                    case DUTY_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getDuty());
                        break;
                    case IS_OLD_PHONE_COLUMN:
                        row.createCell(c).setCellValue(telephoneTemp.getIsoldphone());
                        break;
                }
            }
        }
        // 文件输出流
        OutputStream outputStream = new FileOutputStream(new File(outputFilePath));
        workBook.write(outputStream);
        // 关闭所有的流
        outputStream.close();
        workBook.close();
    }

    /**
     * 如果是纯数字,将单元格类型转为String
     *
     * @param cell
     */
    private static void numberToString(Cell cell) {
        if (cell.getCellTypeEnum() == CellType.NUMERIC) {
            cell.setCellType(CellType.STRING);
        }
    }

    /**
     * 如果是String则转换成number
     *
     * @param cell
     */
    private static void stringToNumber(Cell cell) {
        if (cell.getCellTypeEnum() == CellType.STRING) {
            cell.setCellType(CellType.NUMERIC);
        }
    }

}
