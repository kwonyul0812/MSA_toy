package com.example.payment.entity;

import com.example.payment.controller.dto.GradleModuleUpdateReq;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = "GRADLE_MODULE", schema = "CLR")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GradleModule{

    @GenericGenerator(name = "SequenceIdGenerator", strategy = "com.example.payment.entity.SequenceIdGenerator",
        parameters = {
            @org.hibernate.annotations.Parameter(name = SequenceIdGenerator.SEQUENCE_ALIAS_PARAMETER, value = "GM"),
            @org.hibernate.annotations.Parameter(name = SequenceIdGenerator.DATE_FORMAT_PARAMETER, value = "yyMMddHHmmssSSS")
        })
    @GeneratedValue(generator = "SequenceIdGenerator")
    @Id
    @Column(name = "ID", nullable = false)
    private String id;

    @Column
    private String name;

    @Column
    private String description;

    @Column
    private String script;

    @Column(name = "GROUP_NAME")
    private String groupName;

    @Column(name = "GROUP_OWNER")
    private String groupOwner;

    @Column(name = "RELATION_CONFIG")
    private String relationConfig;

    public GradleModule update(GradleModuleUpdateReq req){
        this.name = req.getName();
        this.description = req.getDescription();
        this.script = req.getScript();
        this.groupName = req.getGroupName();
        this.groupOwner = req.getGroupOwner();
        this.relationConfig = req.getRelationConfig();
        return this;
    }
}
