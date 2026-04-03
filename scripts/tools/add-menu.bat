@echo off
echo Adding registry menu...

docker exec -i cloud-govern-mysql mysql -uroot -proot123 cloud_govern < d:\IDEA\project\cloud-govern\scripts\tools\add-registry-menu.sql

echo Done.
pause
