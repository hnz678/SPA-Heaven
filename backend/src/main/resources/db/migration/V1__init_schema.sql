create table users (
    id bigint not null auto_increment,
    email varchar(120) not null unique,
    password_hash varchar(255) not null,
    role varchar(30) not null,
    full_name varchar(80) not null,
    active boolean not null default true,
    created_at datetime not null default current_timestamp,
    primary key (id)
) engine=InnoDB;

create table clients (
    id bigint not null,
    preferred_therapist_gender varchar(10),
    primary key (id),
    constraint fk_clients_user foreign key (id) references users(id)
) engine=InnoDB;

create table therapists (
    id bigint not null,
    priority_weight int not null,
    gender varchar(10) not null,
    active boolean not null default true,
    primary key (id),
    constraint fk_therapists_user foreign key (id) references users(id)
) engine=InnoDB;

create table services (
    id bigint not null auto_increment,
    name varchar(80) not null unique,
    duration_minutes int not null,
    price decimal(10,2) not null,
    primary key (id)
) engine=InnoDB;

create table reservations (
    id bigint not null auto_increment,
    client_id bigint not null,
    service_id bigint not null,
    assigned_therapist_id bigint not null,
    created_by_user_id bigint not null,
    created_by_role varchar(20) not null,
    reservation_start datetime not null,
    reservation_end datetime not null,
    status varchar(20) not null,
    payment_status varchar(20) not null,
    attendance_status varchar(20) not null,
    no_show_charged boolean not null default false,
    notes varchar(500),
    created_at datetime not null default current_timestamp,
    updated_at datetime not null default current_timestamp,
    primary key (id),
    constraint fk_reservations_client foreign key (client_id) references users(id),
    constraint fk_reservations_service foreign key (service_id) references services(id),
    constraint fk_reservations_therapist foreign key (assigned_therapist_id) references therapists(id),
    constraint fk_reservations_created_by foreign key (created_by_user_id) references users(id)
) engine=InnoDB;

create table reservation_status_history (
    id bigint not null auto_increment,
    reservation_id bigint not null,
    from_status varchar(20) not null,
    to_status varchar(20) not null,
    actor varchar(150) not null,
    note varchar(300),
    created_at datetime not null default current_timestamp,
    primary key (id),
    constraint fk_history_reservation foreign key (reservation_id) references reservations(id)
) engine=InnoDB;

create table payments (
    id bigint not null auto_increment,
    reservation_id bigint not null,
    kind varchar(20) not null,
    amount decimal(10,2) not null,
    status varchar(20) not null,
    reference_code varchar(80) not null,
    created_at datetime not null default current_timestamp,
    primary key (id),
    constraint fk_payments_reservation foreign key (reservation_id) references reservations(id)
) engine=InnoDB;

create table reassignment_requests (
    id bigint not null auto_increment,
    reservation_id bigint not null,
    requested_by_user_id bigint not null,
    current_therapist_id bigint not null,
    requested_therapist_id bigint,
    reason varchar(500) not null,
    status varchar(20) not null,
    reviewed_by_user_id bigint,
    review_note varchar(500),
    created_at datetime not null default current_timestamp,
    reviewed_at datetime,
    primary key (id),
    constraint fk_reassign_reservation foreign key (reservation_id) references reservations(id),
    constraint fk_reassign_requested_by foreign key (requested_by_user_id) references users(id),
    constraint fk_reassign_current_therapist foreign key (current_therapist_id) references therapists(id),
    constraint fk_reassign_requested_therapist foreign key (requested_therapist_id) references therapists(id),
    constraint fk_reassign_reviewed_by foreign key (reviewed_by_user_id) references users(id)
) engine=InnoDB;

create table therapist_block_requests (
    id bigint not null auto_increment,
    therapist_id bigint not null,
    requested_by_user_id bigint not null,
    start_time datetime not null,
    end_time datetime not null,
    reason varchar(500) not null,
    status varchar(20) not null,
    reviewed_by_user_id bigint,
    review_note varchar(500),
    created_at datetime not null default current_timestamp,
    reviewed_at datetime,
    primary key (id),
    constraint fk_block_request_therapist foreign key (therapist_id) references therapists(id),
    constraint fk_block_request_requested_by foreign key (requested_by_user_id) references users(id),
    constraint fk_block_request_reviewed_by foreign key (reviewed_by_user_id) references users(id)
) engine=InnoDB;

create table therapist_block_times (
    id bigint not null auto_increment,
    therapist_id bigint not null,
    request_id bigint not null unique,
    start_time datetime not null,
    end_time datetime not null,
    primary key (id),
    constraint fk_block_times_therapist foreign key (therapist_id) references therapists(id),
    constraint fk_block_times_request foreign key (request_id) references therapist_block_requests(id)
) engine=InnoDB;

create table audit_logs (
    id bigint not null auto_increment,
    actor varchar(80) not null,
    action_type varchar(80) not null,
    target_type varchar(80) not null,
    target_id varchar(80) not null,
    reason varchar(500),
    detail varchar(1000),
    created_at datetime not null default current_timestamp,
    primary key (id)
) engine=InnoDB;

create table email_notifications (
    id bigint not null auto_increment,
    recipient varchar(120) not null,
    subject varchar(160) not null,
    body varchar(2000) not null,
    status varchar(20) not null,
    created_at datetime not null default current_timestamp,
    primary key (id)
) engine=InnoDB;
