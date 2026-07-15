update csmenu set action = concat(action, (select action from csmenu where dkey = 6505)) where dkey = 30212;
update csmenu set action = replace(action, '6505', '30212') where dkey = 30212;

update csmenu set action = concat(action, (select action from csmenu where dkey = 6504)) where dkey = 30213;
update csmenu set action = replace(action, '6504', '30213') where dkey = 30213;

update csmenu set action = concat(action, (select action from csmenu where dkey = 30208)) where dkey = 30214;
update csmenu set action = replace(action, '30208', '30214') where dkey = 30214;

update csmenu set action = concat(action, (select action from csmenu where dkey = 30209)) where dkey = 30215;
update csmenu set action = replace(action, '30209', '30215') where dkey = 30215;

update csmenu set action = concat(action, (select action from csmenu where dkey = 30210)) where dkey = 30216;
update csmenu set action = replace(action, '30210', '30216') where dkey = 30216;

update csmenu set action = concat(action, (select action from csmenu where dkey = 30219)) where dkey = 30218;
update csmenu set action = replace(action, '30219', '30218') where dkey = 30218;

update csmenu set action = concat(action, (select action from csmenu where dkey = 30220)) where dkey = 30221;
update csmenu set action = replace(action, '30220', '30221') where dkey = 30221;

update csmenu set action = concat(action, (select action from csmenu where dkey = 30227)) where dkey = 7100;
update csmenu set action = replace(action, '30227', '7100') where dkey = 7100;

update csmenu set action = concat(action, (select action from csmenu where dkey = 30228)) where dkey = 7101;
update csmenu set action = replace(action, '30228', '7101') where dkey = 7101;

update csmenu set action = concat(action, (select action from csmenu where dkey = 30229)) where dkey = 7102;
update csmenu set action = replace(action, '30229', '7102') where dkey = 7102;