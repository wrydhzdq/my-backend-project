package com.smartcanteen.queue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcanteen.queue.entity.QueueRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface QueueRecordMapper extends BaseMapper<QueueRecord> {

    @Select("SELECT * FROM queue_record WHERE status = 0 ORDER BY queue_time ASC")
    List<QueueRecord> getWaitingQueue();

    @Select("SELECT COUNT(*) FROM queue_record WHERE status = 0")
    Integer getWaitingCount();

    @Update("UPDATE queue_record SET status = 3, update_time = NOW() " +
            "WHERE status = 1 AND expire_time < NOW()")
    Integer expireTimeoutRecords();
}