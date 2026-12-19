CREATE TABLE membership (
    id UUID PRIMARY KEY ,
    member_id UUID NOT NULL,
    status varchar(20) NOT NULL,
    valid_until TIMESTAMPTZ NOT NULL

);

CREATE UNIQUE INDEX one_membership_per_member
    ON membership (member_id);