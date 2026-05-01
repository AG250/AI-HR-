create table interview_evaluations
(
    id                      bigint auto_increment comment '评分ID'
        primary key,
    session_id              varchar(36)                        not null comment '面试会话ID',
    question_id             bigint                             null comment '问题ID',
    question                longtext                           null comment '问题',
    answer                  longtext                           null comment '回答',
    score                   int                                null comment '评分(0-10)',
    feedback                text                               null comment 'AI反馈',
    created_at              datetime default CURRENT_TIMESTAMP null comment '创建时间',
    project_experience      int                                null comment '项目经验评分',
    skill_match             int                                null comment '技术匹配度评分',
    content_completeness    int                                null comment '内容完整性评分',
    structure_clarity       int                                null comment '结构清晰度评分',
    expression_professional int                                null comment '表达专业性评分',
    message_id              bigint                             null comment '关联回答消息ID'
)
    comment '面试评分表';

create index idx_evaluation_message
    on interview_evaluations (message_id);

create index idx_evaluation_question
    on interview_evaluations (question_id);

create index idx_evaluation_session
    on interview_evaluations (session_id);

create table interview_messages
(
    id           bigint auto_increment comment '消息ID'
        primary key,
    session_id   varchar(36)                        not null comment '面试会话ID',
    question_id  bigint                             null comment '关联问题ID',
    role         varchar(10)                        not null comment '角色 : AI: AI面试官, USER: 用户, SYSTEM: 系统消息',
    content      longtext                           not null comment '消息内容',
    created_at   datetime default CURRENT_TIMESTAMP null comment '创建时间',
    message_type varchar(30)                        null comment 'QUESTION/ANSWER/FOLLOWUP'
)
    comment '面试对话记录表';

create index idx_message_question
    on interview_messages (question_id);

create index idx_message_session
    on interview_messages (session_id);

create index idx_message_session_time
    on interview_messages (session_id, created_at);

create table interview_questions
(
    id                 bigint auto_increment comment '问题ID'
        primary key,
    session_id         varchar(36)                        not null comment '会话ID',
    question_text      text                               null comment '问题内容',
    question_type      varchar(50)                        null comment '问题类型',
    knowledge_point    varchar(100)                       null comment '知识点',
    parent_question_id bigint                             null comment '追问来源问题',
    created_at         datetime default CURRENT_TIMESTAMP null,
    question_order     int                                null comment '问题顺序',
    is_followup        tinyint  default 0                 null comment '是否追问: 0主问题 1追问'
);

create index idx_question_session_order
    on interview_questions (session_id, question_order);

create table interview_reports
(
    id              bigint auto_increment comment '报告ID'
        primary key,
    session_id      varchar(36)                        not null comment '面试会话ID',
    summary         text                               null comment 'AI总结',
    strengths       text                               null comment '优势',
    weaknesses      text                               null comment '不足',
    report_file_url varchar(255)                       null comment 'PDF报告地址',
    created_at      datetime default CURRENT_TIMESTAMP null comment '创建时间',
    suggestions     text                               null comment '改进建议',
    constraint idx_unique_session_id
        unique (session_id)
)
    comment '面试报告表';

create index idx_report_session
    on interview_reports (session_id);

create table interview_resume_analysis
(
    id            bigint auto_increment comment '分析ID'
        primary key,
    analysis_json json                               null comment '简历分析结果',
    created_at    datetime default CURRENT_TIMESTAMP null comment '创建时间',
    resume_id     bigint                             null comment '关联的简历ID'
)
    comment '简历AI分析结果';

create table interview_sessions
(
    id                  varchar(36)                           not null comment '面试会话ID'
        primary key,
    user_id             bigint                                not null comment '用户ID',
    resume_id           bigint                                null comment '使用的简历ID',
    resume_analysis_id  bigint                                null comment '关联的简历分析ID',
    status              varchar(20) default 'CREATED'         null comment '面试状态',
    start_time          datetime                              null comment '面试开始时间',
    end_time            datetime                              null comment '面试结束时间',
    created_at          datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    current_question_id bigint                                null comment '当前问题ID'
)
    comment 'AI面试会话表';

create index idx_session_analysis
    on interview_sessions (resume_analysis_id);

create index idx_session_status
    on interview_sessions (status);

create index idx_session_user
    on interview_sessions (user_id);

create table resumes
(
    id            bigint auto_increment comment '简历ID'
        primary key,
    user_id       bigint                                not null comment '所属用户ID',
    file_url      varchar(255)                          not null comment '简历文件存储地址',
    parsed_text   longtext                              null comment '解析后的简历文本',
    status        varchar(20) default 'PENDING'         null comment '解析状态',
    created_at    datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    file_name     varchar(255)                          null comment '文件名',
    file_hash     varchar(64)                           null comment '文件hash',
    retry_count   int         default 0                 null comment '重试次数',
    error_message text                                  null comment '失败原因'
)
    comment '用户简历表';

create index idx_resume_user
    on resumes (user_id);

create table users
(
    id         bigint auto_increment comment '用户ID'
        primary key,
    username   varchar(50)                        not null comment '用户名',
    email      varchar(100)                       not null comment '邮箱',
    password   varchar(255)                       not null comment '密码(加密存储)',
    created_at datetime default CURRENT_TIMESTAMP null comment '创建时间',
    updated_at datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint email
        unique (email)
)
    comment '系统用户表';

