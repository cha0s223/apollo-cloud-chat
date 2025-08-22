interface ApiResponse<T> {
    code: string;            // 请求是否成功
    data: T;                    // 返回的数据
    message?: string;           // 可选的提示信息
    timestamp: number;          // 时间戳
  }

interface MessageType<T>{
  msType: string,
  data: T
}

interface ChatMessage {
  id: string;
  type: string;
  fromId: string;            // 发送者ID
  toId: string;              // 接受者ID
  isGroup: string;         // 接受者群ID
  sendTime: string;            // 发送时间
  sendText:string;
  fileUrl:string;
  fileName:string;
  fileSize:number;
}



interface FileVo{
  fileUrl:string;
  fileName:string;
  fileSize:number;
}

interface SearchUserVo{
  onlyId:string,
  nickName:string,
  sex:string,
  userImg:string
}

interface UserApplyVo{
  id:number,
  userId:string,
  applyId:string,
  status:string,
  applyTime:string,
}

interface UserApplyDetailVo{
  id:number,
  userId:string,
  applyId:string,
  status:string,
  applyTime:string,
  applyNickName: string,
  applySex: string,
  applyUserImg:string,
  isMyApply:boolean,
}

interface GroupApplyDetailVo{
  id:number,
  userId:string,
  userNickName: string,
  userSex: string,
  userImg:string,
  applyId:string,
  status:string,
  ownerId:string,
  applyTime:string,
  applyGroupName:string,
  applyGroupUser: SearchUserVo[],
}

interface ApplyDao{
  userId:string,
  applyId:string
}

interface UserConfirmDao{
  id:number,
  userId:string,
  applyId:string,
  status:string,
  applyTime:string
}

interface ApplyGroupDao{
  userId:number,
  userOnlyId:string,
  applyId:string,
}
interface GroupConfirmDao{
  id:number,
  userId:string,
  applyId:string,
  status:string,
  applyTime:string
}

interface PrivateChatHistoryDao{
  friendId:string,
  page: number,
  size: number
}

interface GroupChatHistoryDao{
  groupId:string,
  page: number,
  size: number
}