create table public.assignment
(
    id                  uuid primary key            not null default gen_random_uuid(),
    course_id           uuid                        not null,
    title               character varying           not null,
    description         text                        not null,
    evaluation_criteria text                        not null,
    created_by          uuid                        not null,
    created_at          timestamp without time zone not null default now(),
    updated_at          timestamp without time zone not null default now(),
    submission_deadline timestamp without time zone not null,
    review_deadline     timestamp without time zone not null,
    stage               character varying           not null default 'SUBMISSION',
    foreign key (course_id) references public.course (id)
        match simple on update no action on delete cascade,
    foreign key (created_by) references public.users (id)
        match simple on update no action on delete set null
);

create table public.assignment_submission
(
    assignment_id uuid                        not null,
    student_id    uuid                        not null,
    submitted_at  timestamp without time zone not null default now(),
    link          character varying,
    file_name     character varying,
    content_type  character varying,
    file_data     bytea,
    primary key (assignment_id, student_id),
    foreign key (assignment_id) references public.assignment (id)
        match simple on update no action on delete cascade,
    foreign key (student_id) references public.users (id)
        match simple on update no action on delete cascade
);

create table public.course
(
    id          uuid primary key            not null default gen_random_uuid(),
    title       character varying(255)      not null,
    description text,
    created_by  uuid                        not null,
    created_at  timestamp without time zone not null,
    updated_at  timestamp without time zone not null,
    is_active   boolean                     not null default true,
    foreign key (created_by) references public.users (id)
        match simple on update no action on delete set null
);

create table public.course_participant
(
    course_id           uuid                        not null,
    user_id             uuid                        not null,
    joined_at           timestamp without time zone not null,
    full_name           character varying(255)      not null,
    educational_program character varying(255)      not null,
    course              integer                     not null,
    group_name          character varying(100),
    primary key (course_id, user_id),
    foreign key (course_id) references public.course (id)
        match simple on update no action on delete cascade,
    foreign key (user_id) references public.users (id)
        match simple on update no action on delete cascade
);

create table public.databasechangelog
(
    id            character varying(255)      not null,
    author        character varying(255)      not null,
    filename      character varying(255)      not null,
    dateexecuted  timestamp without time zone not null,
    orderexecuted integer                     not null,
    exectype      character varying(10)       not null,
    md5sum        character varying(35),
    description   character varying(255),
    comments      character varying(255),
    tag           character varying(255),
    liquibase     character varying(20),
    contexts      character varying(255),
    labels        character varying(255),
    deployment_id character varying(10)
);

create table public.databasechangeloglock
(
    id          integer primary key not null,
    locked      boolean             not null,
    lockgranted timestamp without time zone,
    lockedby    character varying(255)
);

create table public.invitation
(
    id                  uuid primary key            not null default gen_random_uuid(),
    course_id           uuid                        not null,
    invited_by          uuid                        not null,
    email               character varying(255)      not null,
    status              character varying(50)       not null default 'PENDING',
    created_at          timestamp without time zone not null,
    updated_at          timestamp without time zone not null,
    expires_at          timestamp without time zone,
    full_name           character varying(255)      not null,
    educational_program character varying(255)      not null,
    course              integer                     not null,
    group_name          character varying(100),
    foreign key (course_id) references public.course (id)
        match simple on update no action on delete cascade,
    foreign key (invited_by) references public.users (id)
        match simple on update no action on delete cascade
);
create unique index invitation_course_email_uq on invitation using btree (course_id, email);

create table public.role
(
    id   integer primary key   not null,
    name character varying(50) not null
);
create unique index role_name_uq on role using btree (name);

create table public.student_profile
(
    user_id    uuid primary key not null,
    university character varying(255),
    faculty    character varying(255),
    course     integer,
    stream     character varying(100),
    group_name character varying(100),
    foreign key (user_id) references public.users (id)
        match simple on update no action on delete cascade
);

create table public.submission_review
(
    assignment_id uuid                        not null,
    submission_id uuid                        not null,
    reviewer_id   uuid                        not null,
    assigned_at   timestamp without time zone not null default now(),
    status        character varying           not null default 'PENDING',
    grade         integer,
    comment       text,
    reviewed_at   timestamp without time zone,
    primary key (assignment_id, submission_id, reviewer_id),
    foreign key (reviewer_id) references public.users (id)
        match simple on update no action on delete cascade,
    foreign key (assignment_id, submission_id) references public.assignment_submission (assignment_id, student_id)
        match simple on update no action on delete cascade
);

create table public.teacher_profile
(
    user_id      uuid primary key not null,
    position     character varying(100),
    organization character varying(255),
    department   character varying(255),
    foreign key (user_id) references public.users (id)
        match simple on update no action on delete cascade
);

create table public.user_role
(
    user_id uuid    not null,
    role_id integer not null,
    primary key (user_id, role_id),
    foreign key (role_id) references public.role (id)
        match simple on update no action on delete cascade,
    foreign key (user_id) references public.users (id)
        match simple on update no action on delete cascade
);

create table public.users
(
    id            uuid primary key            not null default gen_random_uuid(),
    email         character varying(255)      not null,
    password_hash character varying(255)      not null,
    first_name    character varying(100)      not null,
    last_name     character varying(100)      not null,
    enabled       boolean                     not null default true,
    locked        boolean                     not null default false,
    reset_token   character varying(255),
    reset_expires timestamp without time zone,
    created_at    timestamp without time zone not null,
    updated_at    timestamp without time zone not null
);
create unique index user_email_uq on users using btree (email);

