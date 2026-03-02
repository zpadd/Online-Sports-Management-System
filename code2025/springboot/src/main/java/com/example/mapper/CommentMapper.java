package com.example.mapper;
import com.example.entity.Comment;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

public interface CommentMapper {

    
    List<Comment> selectAll(Comment comment);

    int insert(Comment comment);


    int updateById(Comment comment);


    @Delete("delete from `comment` where Post_id=#{id}")
    int deleteById(Integer id);

    void update(Comment comment);

    @Update("UPDATE comment SET status = '已审核' WHERE Post_id = #{id}")
    void auditComment(int id);

    @Select("select * from `comment` where Post_id=#{id}")
    Comment selectById(Integer id);

    @Update("UPDATE comment SET ViewCount=ViewCount+1 WHERE Post_id=#{id}")
    void updateViewCount(Integer id);

    @Update("UPDATE comment SET LikeCount=LikeCount+1 WHERE Post_id=#{id}")
    void updateLikeCount(Integer id);

    @Update("UPDATE comment SET LikeCount=LikeCount-1 WHERE Post_id=#{id}")
    void updatenoLikeCount(Integer id);

    @Select("select * from `comment` where User_id=#{id}")
    List<Comment> selectByuserId(Integer id);

    @Update("UPDATE comment SET status = '待审核' WHERE Post_id = #{id}")
    void auditComment1(String id);

    List<Comment> selectAllY(Comment comment);
}
