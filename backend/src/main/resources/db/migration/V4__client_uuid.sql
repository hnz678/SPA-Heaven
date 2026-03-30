alter table clients
    add column client_uuid char(36) null;

update clients
set client_uuid = uuid()
where client_uuid is null;

alter table clients
    modify column client_uuid char(36) not null,
    add unique key uk_clients_client_uuid (client_uuid);
