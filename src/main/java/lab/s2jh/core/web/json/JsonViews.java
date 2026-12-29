package lab.s2jh.core.web.json;

public class JsonViews {

    public interface Public {
    }

    public interface Web {
    }

    public interface App extends Public {
    }

    public interface List {
    }

    public interface Detail {
    }

    public interface mapList {
    }

    public interface AppList extends App, List {
    }

    public interface AppDetail extends App, Detail {
    }

    public interface Admin extends App, List, Public, mapList, Web {
    }

    public interface Database extends Admin {

    }

}
