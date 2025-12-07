#!/bin/bash

pwd > pwd.txt
DIR=`cat pwd.txt`

# --データベース作成
sudo -u postgres psql < dump/CREATE_DATABASE.sql
PGPASSWORD=password psql -h 127.0.0.1 -U userid log_schedule < dump/log_schedule.ddl
PGPASSWORD=password psql -h 127.0.0.1 -U userid log_schedule < dump/holiday.txt

# Tomcat連携
cp conf/logschedule.conf /etc/nginx/default.d/.
# systemctl restart nginx

# LogSchedule
# systemctl stop tomcat
cd /usr/local/tomcat/webapps
rm -rf LogSchedule.war
rm -rf LogSchedule
cp $DIR/LogSchedule.war /usr/local/tomcat/webapps/.
chown tomcat:tomcat /usr/local/tomcat/webapps/LogSchedule.war
# systemctl start tomcat

rm pwd.txt
