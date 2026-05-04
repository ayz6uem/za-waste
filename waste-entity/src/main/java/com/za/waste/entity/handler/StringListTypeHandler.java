package com.za.waste.entity.handler;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.lang.reflect.Type;
import java.util.List;

@MappedJdbcTypes(JdbcType.VARCHAR)
@MappedTypes(List.class)
public class StringListTypeHandler extends JsonTypeHandler<List<String>> {
    
    private static final Type TYPE = new TypeReference<List<String>>() {}.getType();
    
    public StringListTypeHandler() {
        super(null);
    }
    
    @Override
    public void setNonNullParameter(java.sql.PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType)
            throws java.sql.SQLException {
        ps.setString(i, JSON.toJSONString(parameter));
    }
    
    @Override
    public List<String> getNullableResult(java.sql.ResultSet rs, String columnName)
            throws java.sql.SQLException {
        return parse(rs.getString(columnName));
    }
    
    @Override
    public List<String> getNullableResult(java.sql.ResultSet rs, int columnIndex)
            throws java.sql.SQLException {
        return parse(rs.getString(columnIndex));
    }
    
    @Override
    public List<String> getNullableResult(java.sql.CallableStatement cs, int columnIndex)
            throws java.sql.SQLException {
        return parse(cs.getString(columnIndex));
    }
    
    private List<String> parse(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        return JSON.parseObject(json, TYPE);
    }
}
