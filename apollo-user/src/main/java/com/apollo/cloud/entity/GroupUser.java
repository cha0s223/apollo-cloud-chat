package com.apollo.cloud.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import java.io.Serializable;

import java.io.Serial;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *  实体类。
 *
 * @author chaos
 * @since 2025-04-09
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("group_user")
public class GroupUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id(keyType = KeyType.Auto)
    private Integer id;

    private String groupId;

    private String userId;

    private String userRole;

    private String userName;


}
