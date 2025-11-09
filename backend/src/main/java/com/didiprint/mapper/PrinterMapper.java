package com.didiprint.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.didiprint.entity.Printer;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PrinterMapper extends BaseMapper<Printer> {
}
