interface FriendAllInfo{
  onlyId:string,
  nickName:string,
  sex:string,
  userImg:string
}

interface UserSelectKeywordDao{
    onlyId:string,
    keyword:string
}

interface UserFriendDetailVo{
  nickName: string;
  userImg: string;
  birthday:string,
  sex:string,
  phone:string,
  email:string,
}

interface SearchGroupVo{
  ownerId:string,
  groupId:string,
  groupName:string,
  searchUserVos:SearchUserVo[],
}
