interface UserFriend{
    onlyId: string,
    nickName: string,
    userImg: string,
}

interface UserGroupDao{
    ownerId: string,
    groupId: string,
    groupName: string,
    groupImg: string,
    groupIntroduction: string,
    groupUser: UserFriend[],
}

interface UserBaseInfo{
    id: number;
    nickName: string;
    onlyId: string;
    userImg: string;
}

type UploadImgDao={
    id: number,
    file: File
}

interface UserAllInfo{
    id: number;
    nickName: string;
    onlyId: string;
    birthday: Date;
    sex: string;
    account: string;
    password: string;
    phone: string;
    email: string;
    userImg: string;
}
interface UserAllInfoDao{
    id: number;
    nickName: string;
    onlyId: string;
    birthday: Date;
    sex: string;
    account: string;
    password: string;
    phone: string;
    email: string;
    userImg: string;
}

interface UserGroupVo{
    ownerId: string;

    groupId: string;

    groupName: string;

    groupImg: string;
    groupIntroduction: string;
}