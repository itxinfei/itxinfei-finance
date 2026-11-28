const getters = {
  sidebar: state => state.app.sidebar,
  device: state => state.app.device,
  token: state => state.user.token,
  avatar: state => state.user.avatar,
  name: state => state.user.name,
  // RBAC：已授权菜单的 URL 集合，供侧边栏按权限显隐
  menuUrls: state => (state.user.menus || []).map(menu => menu.url)
}
export default getters
